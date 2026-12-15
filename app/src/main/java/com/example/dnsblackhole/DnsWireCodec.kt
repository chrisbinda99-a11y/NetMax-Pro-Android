// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.dnsblackhole

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

/**
 * Pure Kotlin RFC 1035 DNS wire-format parser and RFC 8914 Extended DNS Error (EDE) builder.
 * Includes strict bounds & compression-pointer loop guards against malformed packets.
 */
object DnsWireCodec {

    const val TYPE_A = 1
    const val TYPE_CNAME = 5
    const val TYPE_AAAA = 28
    const val TYPE_OPT = 41
    const val CLASS_IN = 1

    const val RCODE_NOERROR = 0
    const val RCODE_NXDOMAIN = 3

    // RFC 8914 Extended DNS Error Codes
    const val EDE_BLOCKED = 15
    const val EDE_FILTERED = 17

    data class DnsQuestion(
        val transactionId: Int,
        val flags: Int,
        val domain: String,
        val qType: Int,
        val qClass: Int,
        val questionEndOffset: Int
    )

    /**
     * Parses the header and first question of an RFC 1035 DNS query packet safely.
     */
    fun parseQuestion(packet: ByteArray, length: Int = packet.size): DnsQuestion? {
        if (length < 12 || packet.size < length) return null
        val txId = ((packet[0].toInt() and 0xFF) shl 8) or (packet[1].toInt() and 0xFF)
        val flags = ((packet[2].toInt() and 0xFF) shl 8) or (packet[3].toInt() and 0xFF)
        val qdCount = ((packet[4].toInt() and 0xFF) shl 8) or (packet[5].toInt() and 0xFF)
        if (qdCount < 1) return null

        val (domain, nextOffset) = readDomainName(packet, length, 12) ?: return null
        if (nextOffset + 4 > length) return null

        val qType = ((packet[nextOffset].toInt() and 0xFF) shl 8) or (packet[nextOffset + 1].toInt() and 0xFF)
        val qClass = ((packet[nextOffset + 2].toInt() and 0xFF) shl 8) or (packet[nextOffset + 3].toInt() and 0xFF)

        return DnsQuestion(
            transactionId = txId,
            flags = flags,
            domain = domain.lowercase(),
            qType = qType,
            qClass = qClass,
            questionEndOffset = nextOffset + 4
        )
    }

    /**
     * Builds a clean RFC 1035 DNS query packet for a given domain and record type (A / AAAA).
     */
    fun buildQueryPacket(domain: String, qType: Int = TYPE_A, txId: Int = 0x4E4D): ByteArray {
        val out = ByteArrayOutputStream()
        writeShort(out, txId)
        writeShort(out, 0x0100) // Standard query, Recursion Desired (RD=1)
        writeShort(out, 1) // QDCOUNT = 1
        writeShort(out, 0) // ANCOUNT = 0
        writeShort(out, 0) // NSCOUNT = 0
        writeShort(out, 0) // ARCOUNT = 0

        val labels = domain.trim().trimEnd('.').split('.').filter { it.isNotEmpty() }
        for (label in labels) {
            val bytes = label.toByteArray(Charsets.US_ASCII)
            if (bytes.size > 63) continue
            out.write(bytes.size)
            out.write(bytes)
        }
        out.write(0) // Root terminator
        writeShort(out, qType)
        writeShort(out, CLASS_IN)
        return out.toByteArray()
    }

    /**
     * Builds an instant zero-timeout Blackhole response:
     * - A queries -> 0.0.0.0 (TTL 60s)
     * - AAAA queries -> :: (TTL 60s)
     * - Optional NXDOMAIN mode or unsupported types -> NXDOMAIN
     * Includes RFC 8914 Extended DNS Error (OPT record with EDE code 15 Blocked / 17 Filtered).
     */
    fun buildBlackholeResponse(
        requestPacket: ByteArray,
        question: DnsQuestion,
        useNxDomain: Boolean = false,
        edeCode: Int = EDE_FILTERED
    ): ByteArray {
        val out = ByteArrayOutputStream()
        val answerNullIp = !useNxDomain && (question.qType == TYPE_A || question.qType == TYPE_AAAA)
        val rcode = if (answerNullIp) RCODE_NOERROR else RCODE_NXDOMAIN
        val rdBit = question.flags and 0x0100
        val responseFlags = 0x8000 or rdBit or 0x0080 or (rcode and 0x000F) // QR=1, RA=1

        // Header (12 bytes)
        writeShort(out, question.transactionId)
        writeShort(out, responseFlags)
        writeShort(out, 1) // QDCOUNT
        writeShort(out, if (answerNullIp) 1 else 0) // ANCOUNT
        writeShort(out, 0) // NSCOUNT
        writeShort(out, 1) // ARCOUNT = 1 (EDNS0 OPT with RFC 8914 EDE)

        // Echo original Question section
        out.write(requestPacket, 12, question.questionEndOffset - 12)

        // Answer section: 0.0.0.0 (A) or :: (AAAA)
        if (answerNullIp) {
            writeShort(out, 0xC00C) // Name pointer to offset 12
            writeShort(out, question.qType)
            writeShort(out, CLASS_IN)
            writeInt(out, 60) // TTL 60s
            if (question.qType == TYPE_A) {
                writeShort(out, 4)
                out.write(byteArrayOf(0, 0, 0, 0))
            } else {
                writeShort(out, 16)
                out.write(ByteArray(16)) // ::
            }
        }

        // Additional section: EDNS0 OPT pseudo-RR carrying RFC 8914 Extended DNS Error
        out.write(0) // Root name
        writeShort(out, TYPE_OPT)
        writeShort(out, 1232) // UDP payload size
        writeInt(out, 0) // Extended RCODE & flags
        writeShort(out, 6) // RDLENGTH = 4 (option header) + 2 (info-code)
        writeShort(out, 15) // EDNS Option Code 15 = Extended DNS Error (RFC 8914)
        writeShort(out, 2) // Option Length = 2 bytes
        writeShort(out, edeCode) // 15 = Blocked, 17 = Filtered

        return out.toByteArray()
    }

    /**
     * Extracts all CNAME target domains from an upstream DNS response packet
     * to detect CNAME-Cloaking (hidden third-party trackers behind first-party subdomains).
     */
    fun extractCnameTargets(responsePacket: ByteArray, length: Int = responsePacket.size): List<String> {
        if (length < 12 || responsePacket.size < length) return emptyList()
        val qdCount = ((responsePacket[4].toInt() and 0xFF) shl 8) or (responsePacket[5].toInt() and 0xFF)
        val anCount = ((responsePacket[6].toInt() and 0xFF) shl 8) or (responsePacket[7].toInt() and 0xFF)
        if (anCount <= 0) return emptyList()

        var offset = 12
        repeat(qdCount) {
            val (_, next) = readDomainName(responsePacket, length, offset) ?: return emptyList()
            offset = next + 4
            if (offset > length) return emptyList()
        }

        val cnames = mutableListOf<String>()
        repeat(anCount) {
            if (offset >= length) return cnames
            val (_, afterName) = readDomainName(responsePacket, length, offset) ?: return cnames
            if (afterName + 10 > length) return cnames
            val rType = ((responsePacket[afterName].toInt() and 0xFF) shl 8) or (responsePacket[afterName + 1].toInt() and 0xFF)
            val rdLength = ((responsePacket[afterName + 8].toInt() and 0xFF) shl 8) or (responsePacket[afterName + 9].toInt() and 0xFF)
            val rdataStart = afterName + 10
            if (rdataStart + rdLength > length) return cnames

            if (rType == TYPE_CNAME) {
                readDomainName(responsePacket, length, rdataStart)?.first?.let { target ->
                    if (target.isNotBlank()) cnames.add(target.lowercase())
                }
            }
            offset = rdataStart + rdLength
        }
        return cnames
    }

    private fun readDomainName(packet: ByteArray, length: Int, startOffset: Int): Pair<String, Int>? {
        val labels = mutableListOf<String>()
        var offset = startOffset
        var jumped = false
        var endOffset = startOffset
        var hops = 0
        val maxHops = 32 // Guard against malicious compression pointer cycles

        while (offset < length && hops < maxHops) {
            val lenByte = packet[offset].toInt() and 0xFF
            if (lenByte == 0) {
                if (!jumped) endOffset = offset + 1
                return Pair(labels.joinToString("."), endOffset)
            }
            if ((lenByte and 0xC0) == 0xC0) {
                if (offset + 1 >= length) return null
                val pointer = ((lenByte and 0x3F) shl 8) or (packet[offset + 1].toInt() and 0xFF)
                if (pointer >= length) return null
                if (!jumped) {
                    endOffset = offset + 2
                    jumped = true
                }
                offset = pointer
                hops++
            } else if ((lenByte and 0xC0) == 0) {
                if (offset + 1 + lenByte > length) return null
                val label = String(packet, offset + 1, lenByte, Charsets.US_ASCII)
                labels.add(label)
                offset += 1 + lenByte
                if (!jumped) endOffset = offset
            } else {
                return null
            }
        }
        return null
    }

    private fun writeShort(out: ByteArrayOutputStream, value: Int) {
        out.write((value ushr 8) and 0xFF)
        out.write(value and 0xFF)
    }

    private fun writeInt(out: ByteArrayOutputStream, value: Int) {
        val buf = ByteBuffer.allocate(4).putInt(value).array()
        out.write(buf)
    }
}
