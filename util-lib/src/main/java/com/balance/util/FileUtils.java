package com.balance.util;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class FileUtils {
    private static final Logger log = LoggerFactory.getLogger(FileUtils.class);

    public static File mkdir(String folderPath) {
        File folder = new File(folderPath);
        if (folder.exists()) {
            if (!folder.isDirectory()) {
                log.error("{} is a file, expected directory.", folderPath);
                throw new RuntimeException(folderPath + " is a file, except directory.");
            }
        } else {
            if (!folder.mkdirs()) {
                log.error("Failed to create directory at path: {}", folderPath);
                throw new RuntimeException("Failed to create directory at path: " + folderPath);
            }
            log.info("Created a directory at path: {}", folderPath);
        }
        return folder;
    }

    public static Collection<File> getFileList(String scanPath, Integer depth) throws NoSuchFileException {
        return getFileList(new File(scanPath), depth);
    }

    public static Collection<File> getFileList(String scanPath, String... excludePaths) throws NoSuchFileException {
        return getFileList(new File(scanPath), 1, excludePaths);
    }

    private static Collection<File> getFileList(File file, Integer depth, String... excludePaths) throws NoSuchFileException {
        if (file == null || !file.exists()) {
            log.error("The folder does not exists which path is {}", file.getPath());
            throw new NoSuchFileException(file.getPath());
        }
        Set<File> result = new HashSet<>();
        for (String excludePath : excludePaths) {
            if (FilenameUtils.directoryContains(excludePath, file.getPath())
                    || FilenameUtils.equals(excludePath, file.getPath()))
                return result;
        }
        if (file.isDirectory()) {
            for (File subFile : Objects.requireNonNull(file.listFiles())) {
                if (subFile.isFile() && !Strings.CS.startsWith(subFile.getName(), ".")) {
                    result.add(subFile);
                }
                if (--depth >= 0 && subFile.isDirectory()) {
                    result.addAll(getFileList(subFile, depth, excludePaths));
                }
            }
        } else if (file.isFile() && !Strings.CS.startsWith(file.getName(), ".")) {
            result.add(file);
        }
        log.info("Get file list at path: {}, scan depth is {}, exclude paths: {}", file.getPath(), depth, String.join(", ", excludePaths));
        return result;
    }

    public static File move(String sourceFolder, String targetFolder, String sourceFileName, String targetFileName, boolean backup) throws NoSuchFileException {
        return move(FilenameUtils.concat(sourceFolder, sourceFileName),
                FilenameUtils.concat(targetFolder, targetFileName), backup);
    }

    public static File move(String sourceFolder, String targetFolder, String sourceFileName, String targetFileName) throws NoSuchFileException {
        return move(FilenameUtils.concat(sourceFolder, sourceFileName),
                FilenameUtils.concat(targetFolder, targetFileName), Boolean.TRUE);
    }

    public static File move(String sourceFolder, String targetFolder, String fileName, boolean backup) throws NoSuchFileException {
        return move(FilenameUtils.concat(sourceFolder, fileName),
                FilenameUtils.concat(targetFolder, fileName), backup);
    }

    public static File move(String sourceFolder, String targetFolder, String fileName) throws NoSuchFileException {
        return move(FilenameUtils.concat(sourceFolder, fileName),
                FilenameUtils.concat(targetFolder, fileName), Boolean.TRUE);
    }

    public static File move(String sourceFilePath, String targetFilePath) throws NoSuchFileException {
        return move(sourceFilePath, targetFilePath, Boolean.TRUE);
    }

    public static File move(String sourceFilePath, String targetFilePath, boolean backup) throws NoSuchFileException {
        File sourceFile = new File(sourceFilePath);
        if (!sourceFile.exists()) {
            log.error("Source file at {} does not exists", sourceFilePath);
            throw new NoSuchFileException(sourceFilePath);
        }
        String sourceFileExtension = FilenameUtils.getExtension(sourceFilePath);
        String targetFullPath = FilenameUtils.getFullPath(targetFilePath);
        String targetBaseName = FilenameUtils.getBaseName(targetFilePath);
        String targetFileExtension = FilenameUtils.getExtension(targetFilePath);
        if (!Strings.CI.equals(sourceFileExtension, targetFileExtension)) {
            log.warn("Source and target file extensions differ; updating target file extensions.");
            targetFilePath = targetFullPath + targetBaseName + "." + sourceFileExtension;
        }
        mkdir(targetFullPath);
        File targetFile = new File(targetFilePath);
        if (targetFile.exists()) {
            if (!targetFile.equals(sourceFile)) {
                log.error("Target file already exists at {}", targetFile.getAbsolutePath());
                throw new RuntimeException("Target file already exists: " + targetFilePath);
            } else {
                log.warn("Source and target file paths are identical: {}", targetFilePath);
            }
            return targetFile;
        }
        if (backup) {
            String backupFolder = FilenameUtils.concat(targetFile.getParent(), "backup");
            mkdir(backupFolder);
            File backupFile = new File(backupFolder, sourceFile.getName());
            if (!backupFile.exists()) {
                try {
                    Files.copy(sourceFile.toPath(), backupFile.toPath());
                    log.info("Created backup file at {}", backupFolder);
                } catch (IOException e) {
                    log.error("Cannot backup file, error info is", e);
                    throw new RuntimeException("Cannot backup file, move file fail");
                }
            } else {
                log.warn("Backup file already exists: {}", backupFile.getPath());
            }
        }
        if (!sourceFile.renameTo(targetFile)) {
            log.error("Cannot move the file from {} to {}", sourceFilePath, targetFilePath);
            throw new RuntimeException("Cannot move the file to " + targetFilePath);
        }

        log.info("Moved file from {} to {} {} backup", sourceFilePath, targetFilePath, backup ? "with" : "without");
        return targetFile;
    }

}
