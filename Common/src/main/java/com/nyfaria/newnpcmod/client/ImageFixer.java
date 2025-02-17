package com.nyfaria.newnpcmod.client;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class ImageFixer {
   public static void fix(String path, int index) {
      try {
         BufferedImage image = ImageIO.read(new File(path));
         int uniqueColor = findUniqueColor(image).getRGB();

         int transparentColor;
         int y;
         int x;
         for(transparentColor = 1; transparentColor < image.getHeight() - 1; ++transparentColor) {
            for(y = 1; y < image.getWidth() - 1; ++y) {
               x = image.getRGB(y, transparentColor);
               if (!isPixelTransparent(x)) {
                  int pixelUp = image.getRGB(y, transparentColor + 1);
                  int pixelDown = image.getRGB(y, transparentColor - 1);
                  int pixelLeft = image.getRGB(y - 1, transparentColor);
                  int pixelRight = image.getRGB(y + 1, transparentColor);
                  if (isPixelTransparent(pixelUp) || isPixelTransparent(pixelDown) || isPixelTransparent(pixelLeft) || isPixelTransparent(pixelRight)) {
                     image.setRGB(y, transparentColor, uniqueColor);
                  }
               }
            }
         }

         transparentColor = (new Color(0, 0, 0, 0)).getRGB();

         for(y = 0; y < image.getHeight(); ++y) {
            for(x = 0; x < image.getWidth(); ++x) {
               if (image.getRGB(x, y) == uniqueColor) {
                  image.setRGB(x, y, transparentColor);
               }
            }
         }

         ImageIO.write(image, "PNG", new File(path));
      } catch (IOException var11) {
         var11.printStackTrace();
      }

   }

   public static boolean isPixelTransparent(int pixel) {
      int alpha = pixel >> 24 & 255;
      return alpha == 0;
   }

   public static Color findUniqueColor(BufferedImage image) {
      Set<Integer> usedColors = new HashSet();

      for(int y = 0; y < image.getHeight(); ++y) {
         for(int x = 0; x < image.getWidth(); ++x) {
            usedColors.add(image.getRGB(x, y));
         }
      }

      int[] commonColors = new int[]{Color.BLACK.getRGB(), Color.WHITE.getRGB(), Color.RED.getRGB(), Color.GREEN.getRGB(), Color.BLUE.getRGB(), Color.CYAN.getRGB(), Color.MAGENTA.getRGB(), Color.YELLOW.getRGB()};
      int[] var8 = commonColors;
      int i = commonColors.length;

      int randomColor;
      for(randomColor = 0; randomColor < i; ++randomColor) {
         int commonColor = var8[randomColor];
         if (!usedColors.contains(commonColor)) {
            return new Color(commonColor);
         }
      }

      Random random = new Random();

      for(i = 0; i < 10000; ++i) {
         randomColor = random.nextInt(16777215) | -16777216;
         if (!usedColors.contains(randomColor)) {
            return new Color(randomColor);
         }
      }

      return null;
   }
}