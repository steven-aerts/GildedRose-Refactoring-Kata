package com.gildedrose

import org.approvaltests.Approvals
import org.approvaltests.reporters.DiffReporter
import org.approvaltests.reporters.UseReporter
import org.junit.jupiter.api.Test

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.PrintStream

@UseReporter(Array(classOf[DiffReporter]))
class GildedRoseApprovalTest {

  @Test
  def thirtyDays(): Unit = {

    val fakeoutput: ByteArrayOutputStream = new ByteArrayOutputStream()
    val originalOut: PrintStream          = System.out
    System.setOut(new PrintStream(fakeoutput))
    System.setIn(new ByteArrayInputStream("a\n".getBytes()))

    try {
      val args: Array[String] = Array("30")
      TexttestFixture.main(args)
    } finally {
      System.setOut(originalOut)
    }
    val output: String = fakeoutput.toString()

    Approvals.verify(output)
  }
}
