package com.ydr.rag;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

// Press Shift twice to open the Search Everywhere dialog and type `show whitespaces`,
// then press Enter. You can now see whitespace characters in your code.
public class Main {

    /**
     * 将图片转换为指定尺寸的 PNG 图标字节数组
     * @param inputFile 原始图片文件
     * @param targetSize 目标图标尺寸（小程序常用 32, 64, 128 等）
     * @return PNG格式的字节数组
     */
    public static File convertToIcon(File inputFile, int targetSize, int targetSize1) throws IOException {
        // 1. 读取原始图片
        BufferedImage originalImage = ImageIO.read(inputFile);

        // 2. 创建一个带有透明通道（ARGB）的目标尺寸画布
        BufferedImage targetImage = new BufferedImage(targetSize, targetSize1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = targetImage.createGraphics();

        // 3. 开启抗锯齿等渲染优化，让缩放后的图标更清晰
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 4. 将原图高质量缩放并绘制到新画布上
        graphics.drawImage(originalImage, 0, 0, targetSize, targetSize, null);
        graphics.dispose(); // 释放图形上下文资源

        // 5. 将处理好的图片写入字节流并转为 PNG 格式
//        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        File oufile = new File("E:\\image\\banner1d.png");
        ImageIO.write(targetImage, "png", oufile);
//        return baos.toByteArray();
        return oufile;
    }

    public static void main(String[] args) {
//        File input = new File("E:\\image\\banner.png");
////        byte[] iconBytes = new byte[0]; // 转换为 64x64 的图标
//        File oufile;
//        try {
//            oufile = convertToIcon(input, 90,80);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }

//        System.out.println("图标转换成功，字节数组长度：" + oufile.getName());
//        ArrayList<String> a = new ArrayList<String>();
//        a.add("a");
//        a.add("b");
//        a.add("a");
//        System.out.println("SIEE:"+a.size());
//
//        Set set = new HashSet<>();
//        set.add("a");
//        set.add("b");
//        set.add("a");
//        System.out.println("set:"+set.size());

    }
}