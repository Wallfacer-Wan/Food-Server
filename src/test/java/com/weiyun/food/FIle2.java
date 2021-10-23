package com.weiyun.food;

import java.io.File;

public class FIle2 {




        private static final String SOURCE = "C:\\Users\\86178\\Desktop\\2019-2020-1《计算机组成与结构》实习报告\\实习报告\\计科1184\\";


        private static final String TARGET = "C:\\Users\\86178\\Desktop\\2019-2020-1《计算机组成与结构》实习报告\\实习报告\\";


        public static void main(String[] args) {
            File sourceFile = new File(SOURCE);
            File targetFile = new File(TARGET);

          sourceFile.renameTo(targetFile);
        }


}

