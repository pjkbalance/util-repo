package com.balance.util;

import com.balance.annotation.ExcelData;
import com.balance.annotation.ExcelSheet;
import com.balance.entity.BaseEntity;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class ExcelUtilsTest {
    private static final Logger log = LoggerFactory.getLogger(ExcelUtilsTest.class);
    ;

    @ExcelSheet(needTitle = true, needIndex = true)
    static class TestData extends BaseEntity {
        @ExcelData(value = 0, titleName = "Name")
        String name;
        @ExcelData(value = 1, titleName = "Age")
        int age;
        @ExcelData(value = 2, titleName = "Date")
        Date date;
        @ExcelData(value = 3, titleName = "localDate")
        LocalDate localDate;
        @ExcelData(value = 4, titleName = "localDateTime")
        LocalDateTime localDateTime;
        @ExcelData(value = 5, titleName = "amount")
        BigDecimal amount;
        @ExcelData(value = 7, titleName = "yearlyIncome")
        Integer yearlyIncome;
        @ExcelData(value = 6, titleName = "salary")
        int salary;
        @ExcelData(value = 8, titleName = "fomular")
        String formula;

        public TestData() {}

        public TestData(String name, int age, Date date, LocalDate localDate, LocalDateTime localDateTime, BigDecimal amount, Integer yearlyIncome, int salary, String fomular) {
            this.name = name;
            this.age = age;
            this.date = date;
            this.localDate = localDate;
            this.localDateTime = localDateTime;
            this.amount = amount;
            this.yearlyIncome = yearlyIncome;
            this.salary = salary;
            this.formula = fomular;
        }
    }

    @Test
    public void testExportExcel() {
        List<TestData> data = Arrays.asList(
                new TestData("Alice", 33, new Date(), LocalDate.now().plusDays(1), LocalDateTime.now().plusDays(2), new BigDecimal("12345.67"), 120000, 10000, ""),
                new TestData("Bob", 25, new Date(), LocalDate.now().plusDays(1), LocalDateTime.now().plusDays(2), new BigDecimal("23456.78"), 90000, 7500, ""),
                new TestData("Charlie", 35, new Date(), LocalDate.now().plusDays(1), LocalDateTime.now().plusDays(2), new BigDecimal("34567.89"), 150000, 12500, "=A3&B3")
        );
        log.info("excel data is {}", data);
        String filePath = "/Users/jiakang/Desktop/test/test.xlsx";
        ExcelUtils.exportExcel(data, TestData.class, filePath, ZoneId.of("Asia/Shanghai"));
    }

    @Test
    public void testImportExcel() {
        String filePath = "/Users/jiakang/Desktop/test/test.xlsx";
        List<TestData> data = ExcelUtils.importExcel(filePath, TestData.class, ZoneId.of("Asia/Shanghai"));
        List<TestData> originData = Arrays.asList(
                new TestData("Alice", 30, new Date(), LocalDate.now().plusDays(1), LocalDateTime.now().plusDays(2), new BigDecimal("12345.67"), 120000, 10000, ""),
                new TestData("Bob", 25, new Date(), LocalDate.now().plusDays(1), LocalDateTime.now().plusDays(2), new BigDecimal("23456.78"), 90000, 7500, ""),
                new TestData("Charlie", 35, new Date(), LocalDate.now().plusDays(1), LocalDateTime.now().plusDays(2), new BigDecimal("34567.89"), 150000, 12500, "=A3&B3")
        );
        log.info("excel data is {}", data);
    }
}