package com.kiras.vacancy.domain.cv

object CvMimeTypes {

    const val PDF = "application/pdf"
    const val DOC = "application/msword"
    const val DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

    val all = listOf(PDF, DOC, DOCX)
}
