package citic.famc.evaluation.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Configuration
public class ExcelConfig {

    /**
     * 创建WorkbookFactory Bean，用于读取Excel文件
     */
    @Bean
    public WorkbookFactory excelWorkbookFactory() {
        log.info("初始化Excel WorkbookFactory");
        return new WorkbookFactory() {};
    }

    /**
     * 从输入流创建Workbook
     */
    public static Workbook createWorkbook(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            throw new IllegalArgumentException("InputStream cannot be null");
        }
        return WorkbookFactory.create(inputStream);
    }
}
