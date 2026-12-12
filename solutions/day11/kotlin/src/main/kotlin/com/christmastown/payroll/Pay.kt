package com.christmastown.payroll

data class Pay(val elfId: String, val week: Week, val amount: Double, val kind: String)
