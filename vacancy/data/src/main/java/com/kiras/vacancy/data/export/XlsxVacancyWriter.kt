package com.kiras.vacancy.data.export

import android.content.Context
import com.kiras.core.domain.stage.InterviewStage
import com.kiras.vacancy.data.R
import com.kiras.vacancy.domain.vacancy.Vacancy
import org.dhatim.fastexcel.HyperLink
import org.dhatim.fastexcel.Workbook
import org.dhatim.fastexcel.Worksheet
import java.io.OutputStream
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.IllformedLocaleException
import java.util.Locale

class XlsxVacancyWriter(
    private val context: Context
) {

    fun write(vacancies: List<Vacancy>, output: OutputStream) {
        val workbook = Workbook(output, APPLICATION_NAME, APPLICATION_VERSION)
        val sheet = workbook.newWorksheet(context.getString(R.string.export_sheet_name))
        writeHeader(sheet)
        vacancies.forEachIndexed { index, vacancy -> writeRow(sheet, index + 1, vacancy) }
        columnWidths.forEachIndexed { column, width -> sheet.width(column, width) }
        sheet.freezePane(1, 1)
        sheet.setAutoFilter(0, 0, headers.lastIndex)
        workbook.finish()
    }

    private fun writeHeader(sheet: Worksheet) {
        headers.forEachIndexed { column, titleRes ->
            sheet.value(0, column, context.getString(titleRes))
            sheet.style(0, column).bold().fillColor(HEADER_FILL_COLOR).set()
        }
    }

    private fun writeRow(sheet: Worksheet, row: Int, vacancy: Vacancy) {
        val progress = vacancy.progress
        var column = 0
        sheet.value(row, column++, vacancy.companyName)
        sheet.value(row, column++, countryName(vacancy.countryCode))
        sheet.value(row, column++, vacancy.positionTitle)
        sheet.value(row, column++, vacancy.sourceSite)
        sheet.value(row, column++, yesNo(vacancy.isRecruiterContact))
        if (vacancy.link.isNotBlank()) {
            sheet.hyperlink(row, column, HyperLink.external(vacancy.link, vacancy.link))
        }
        column++
        vacancy.appliedDate?.let { date ->
            sheet.value(row, column, date)
            sheet.style(row, column).format(DATE_FORMAT).set()
        }
        column++
        sheet.value(row, column++, vacancy.salary.orEmpty())
        sheet.value(row, column++, vacancy.cv.displayName)
        sheet.value(row, column++, yesNo(progress.isCvSent))
        sheet.value(row, column++, yesNo(progress.isFirstStagePassed))
        sheet.value(row, column++, yesNo(progress.isSecondStagePassed))
        sheet.value(row, column++, yesNo(progress.isFinalStagePassed))
        sheet.value(row, column++, yesNo(progress.hasOffer))
        sheet.value(row, column++, yesNo(progress.isRejected))
        sheet.value(row, column++, currentStageLabel(vacancy))
        sheet.value(row, column++, vacancy.notes.orEmpty())
        sheet.value(row, column, LocalDateTime.ofInstant(vacancy.createdAt, ZoneId.systemDefault()))
        sheet.style(row, column++).format(DATE_TIME_FORMAT).set()
        sheet.value(row, column, LocalDateTime.ofInstant(vacancy.updatedAt, ZoneId.systemDefault()))
        sheet.style(row, column).format(DATE_TIME_FORMAT).set()
    }

    private fun yesNo(value: Boolean): String {
        return context.getString(if (value) R.string.export_yes else R.string.export_no)
    }

    private fun currentStageLabel(vacancy: Vacancy): String {
        if (vacancy.progress.isRejected) return context.getString(R.string.export_stage_rejected)
        val labelRes = when (vacancy.progress.currentStage) {
            InterviewStage.NOT_SENT -> R.string.export_stage_not_sent
            InterviewStage.CV_SENT -> R.string.export_stage_cv_sent
            InterviewStage.FIRST_STAGE -> R.string.export_stage_first
            InterviewStage.SECOND_STAGE -> R.string.export_stage_second
            InterviewStage.FINAL_STAGE -> R.string.export_stage_final
            InterviewStage.OFFER -> R.string.export_stage_offer
        }
        return context.getString(labelRes)
    }

    private fun countryName(code: String): String {
        return try {
            Locale.Builder().setRegion(code).build().getDisplayCountry(Locale.ENGLISH).ifBlank { code }
        } catch (e: IllformedLocaleException) {
            code
        }
    }

    private val headers = listOf(
        R.string.export_column_company,
        R.string.export_column_country,
        R.string.export_column_position,
        R.string.export_column_site,
        R.string.export_column_recruiter,
        R.string.export_column_link,
        R.string.export_column_applied,
        R.string.export_column_salary,
        R.string.export_column_cv,
        R.string.export_column_cv_sent,
        R.string.export_column_first_stage,
        R.string.export_column_second_stage,
        R.string.export_column_final_stage,
        R.string.export_column_offer,
        R.string.export_column_rejected,
        R.string.export_column_current_stage,
        R.string.export_column_notes,
        R.string.export_column_created,
        R.string.export_column_updated
    )

    private val columnWidths = listOf(24.0, 18.0, 28.0, 16.0, 14.0, 40.0, 14.0, 18.0, 28.0, 10.0, 10.0, 10.0, 12.0, 10.0, 10.0, 16.0, 40.0, 18.0, 18.0)

    private companion object {
        const val APPLICATION_NAME = "JobTracker"
        const val APPLICATION_VERSION = "1.0"
        const val HEADER_FILL_COLOR = "D6E3FF"
        const val DATE_FORMAT = "yyyy-mm-dd"
        const val DATE_TIME_FORMAT = "yyyy-mm-dd hh:mm"
    }
}
