package com.bsb.newmobile.coreui.screen.ack

import com.bsb.newmobile.coreui.R

/** Sample receipts for the ACK previews only, using the VA ACK design's copy. */
internal object AckPreviewData {

    val recipient = AckSection.Party(
        title = AckText.Raw("Penerima Pembayaran"),
        name = "Pajak Daerah Belitung",
        subtitle = AckText.Raw("905328000123456"),
    )

    val details = AckSection.Details(
        title = AckText.Raw("Detail Transaksi"),
        rows = listOf(
            AckRow.Text(AckText.Raw("Jenis Layanan"), AckText.Raw("BAKEUDA PGK PBB")),
            AckRow.Text(AckText.Raw("Layanan Transfer"), AckText.Raw("Virtual Account")),
            AckRow.Amount(AckText.Raw("Nominal Tagihan"), 250_000),
            ackFeeRow(AckText.Raw("Biaya Admin"), 2_500),
        ),
        total = AckRow.Amount(AckText.Raw("Total Pembayaran"), 252_500),
    )

    val detailsWithLongValueAndFreeFee = AckSection.Details(
        title = AckText.Raw("Detail Transaksi"),
        rows = listOf(
            AckRow.Text(
                AckText.Raw("Jenis Layanan"),
                AckText.Raw("Dinas Lingkungan Hidup Kabupaten Belitung Timur"),
            ),
            AckRow.Amount(AckText.Raw("Nominal Tagihan"), 1_250_000),
            ackFeeRow(AckText.Raw("Biaya Admin"), 0),
        ),
        total = AckRow.Amount(AckText.Raw("Total Pembayaran"), 1_250_000),
    )

    val sender = AckSection.Party(
        title = AckText.Raw("Pengirim"),
        name = "ROBET DAVIS CHANIAGO",
        subtitle = AckText.Raw("Bank Sumsel Babel - 19309****77"),
    )

    val senderWithNote = sender.copy(note = "Bayar PBB rumah Belitung tahun 2026")

    val additionalInfo = AckAdditionalInfo(
        rows = listOf(
            "amountType" to "CLOSED",
            "patientName" to "IMRON",
            "billingId" to "739413",
            "patientId" to "17118",
            "billType" to "outpatient",
            "mrn" to "36867",
            "partnerReferenceNo" to "SIMRS-VA-20260629144413-739413",
            "billingNo" to "0013.046092",
            "usageType" to "SINGLE",
        ).map { (label, value) -> AckRow.Text(AckText.Raw(label), AckText.Raw(value)) },
    )

    val success = AckReceipt(
        id = "TRX-VA-202612080930120001",
        status = AckStatus.SUCCESS,
        title = AckText.Raw("Pembayaran Berhasil"),
        transactedAt = "20 Agustus 2025 - 04:20 WIB",
        reference = "12345678901234567890123456789",
        sections = listOf(recipient, details, sender),
        additionalInfo = additionalInfo,
        footerNote = AckText.Res(R.string.ack_message_valid_receipt),
    )

    val failed = success.copy(
        status = AckStatus.FAILED,
        title = AckText.Raw("Pembayaran Gagal"),
        failureMessage = AckText.Raw(
            "Pembayaran Virtual Account gagal. Cek riwayat transaksi sebelum mencoba lagi."
        ),
    )

    val pending = success.copy(
        status = AckStatus.PENDING,
        title = AckText.Raw("Pembayaran Dalam Proses"),
    )

    val scheduled = AckReceipt(
        id = "BSB20250820004202",
        status = AckStatus.SUCCESS,
        title = AckText.Raw("Jadwal Transfer Berhasil\nDibuat"),
        iconOverride = R.drawable.ic_check_circle,
        transactedAt = "20 Agustus 2025 - 04:20 WIB",
        reference = "BSB20250820004202",
        sections = listOf(
            AckSection.Party(
                title = AckText.Raw("Penerima"),
                name = "MUHAMMAD YAHYA",
                subtitle = AckText.Raw("Bank Sumsel Babel - 1988877999"),
            ),
            AckSection.Details(
                title = AckText.Raw("Jadwal Transfer"),
                rows = listOf(
                    AckRow.Text(AckText.Raw("Frekuensi"), AckText.Raw("Setiap Bulan")),
                    AckRow.Text(AckText.Raw("Tanggal Transfer"), AckText.Raw("Tanggal 25 setiap bulan")),
                    AckRow.Text(AckText.Raw("Periode"), AckText.Raw("Des 2026 - Mei 2027")),
                    AckRow.Text(AckText.Raw("Banyaknya Transfer"), AckText.Raw("6 kali")),
                    AckRow.Text(AckText.Raw("Transfer Berikutnya"), AckText.Raw("25 Desember 2026")),
                    AckRow.Text(AckText.Raw("Waktu Proses"), AckText.Raw("06.00–09.00 WIB")),
                ),
            ),
            AckSection.Details(
                title = AckText.Raw("Detail Transaksi"),
                rows = listOf(
                    AckRow.Text(AckText.Raw("Layanan Transfer"), AckText.Raw("Transfer Sesama")),
                    AckRow.Amount(AckText.Raw("Nominal Transfer"), 500_000),
                    ackFeeRow(AckText.Raw("Biaya Layanan"), 0),
                ),
                total = AckRow.Amount(AckText.Raw("Total per Transfer"), 500_000),
            ),
            senderWithNote.copy(title = AckText.Raw("Pengirim")),
        ),
        banners = listOf(AckText.Raw("Pastikan saldo cukup sebelum pukul 06.00 WIB pada 25 Desember 2026.")),
        footerNote = AckText.Raw("Bukti transfer tersedia di Riwayat Transfer setelah transfer diproses."),
        footer = AckFooter.Scheduled,
    )
}
