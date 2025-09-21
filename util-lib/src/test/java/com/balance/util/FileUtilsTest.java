package com.balance.util;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.NoSuchFileException;
import java.util.Collection;

public class FileUtilsTest {
    private static final Logger logger = LoggerFactory.getLogger(FileUtils.class);

    @Test
    public void testMkdir() {
        logger.info("start to test mkdir");
        FileUtils.mkdir("/Users/jiakang/Desktop/test");
//        FileUtils.mkdir("/Users/jiakang/Desktop/test/1.txt");
//        FileUtils.mkdir("/Users/jiakang/Desktop/test/aaa");
    }

    @Test
    public void testGetFileList() throws NoSuchFileException {
        logger.info("start to test get file list");
        Collection<File> fileList;
//        fileList=  FileUtils.getFileList("/Users/jiakang/Movies/-Series");
//        fileList = FileUtils.getFileList("/Users/jiakang/Movies/000");
//        fileList= FileUtils.getFileList("/Users/jiakang/Movies/-Series", 3);
//        logger.info("size is {}, content is {}", fileList.size(), fileList);
    }

    @Test
    public void testMove() throws NoSuchFileException {
        logger.info("start to test move file");
//        FileUtils.move("/Users/jiakang/Movies/-Series/-0/晚酌的流派4夏篇01.mp4",
//                "/Users/jiakang/Desktop/晚酌的流派4夏篇01", false);
    }
}