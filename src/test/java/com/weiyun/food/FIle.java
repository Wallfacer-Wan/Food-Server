package com.weiyun.food;

import java.io.File;

public class FIle {




        private static final String SOURCE = "C:\\Users\\86178\\Desktop\\新建文件夹 (2)\\2020-2021-1《计算机组成与结构》课程实习报告\\计科1194";


    public static String TARGET = "C:\\Users\\86178\\Desktop\\学生2\\计科1194\\";


        public static void main(String[] args) {
            File sourceFile = new File(SOURCE);
            File targetFile = new File(TARGET);

            if (!targetFile.exists()) {
                targetFile.mkdir();
            }
            moveFile(sourceFile);
        }
    private static void moveFile(File sourceFile) {
        File[] fileArray = sourceFile.listFiles();
        for (File file : fileArray) {
            if (file.isDirectory()) {
                moveFile(file);
            } else {
                    File targetFile = new File(TARGET + file.getName());
                    if (targetFile.exists()) {
                        System.out.println("文件已存在");
                    } else {
                        file.renameTo(targetFile);
                        System.out.println("移动文件成功");
                    }
            }
            file.delete();
        }
    }

        }



