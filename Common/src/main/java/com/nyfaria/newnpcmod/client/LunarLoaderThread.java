package com.nyfaria.newnpcmod.client;

import com.nyfaria.newnpcmod.Constants;
import com.nyfaria.newnpcmod.api.CustomSkinManager;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;

public class LunarLoaderThread extends Thread {
   public void run() {
      super.run();
      Path dir = Path.of(System.getProperty("user.home") + "\\.lunarclient\\textures\\assets\\lunar\\cosmetics\\cloaks", new String[0]);
      if (Files.isDirectory(dir, new LinkOption[0])) {
         try {
            List<Path> list = Files.list(dir).filter((file) -> {
               List<String> alreadyLoaded = CustomSkinManager.getAllLunarCapeFiles().stream().map((texture) -> {
                  return texture.getLocation().getPath().replace("textures/generated/", "");
               }).toList();
               String fileName = file.getFileName().toString().split("\\.")[0];
               return !file.endsWith(".mcmeta") && !alreadyLoaded.contains(fileName);
            }).toList();
            list.forEach((path) -> {
               try {
                  String webpPath = path.toString();
                  String pngPath = path.toString().replace(".webp", ".png");
                  if (!path.getFileName().toString().endsWith(".mcmeta") && webpPath.endsWith("webp")) {
                     (new File(pngPath)).getParentFile().mkdirs();
                     BufferedImage originalImage = ImageIO.read(new File(webpPath));
                     convertWebPToPNG(path.toString(), path.toString().replace(".webp", ".png"));
                     int originalWidth = ImageIO.read(new File(pngPath)).getWidth();
                     int originalHeight = ImageIO.read(new File(pngPath)).getHeight();
                     if ((float)originalWidth / (float)originalHeight < 1.5F) {
                        cropImage(pngPath, new Rectangle(0, 0, originalWidth, originalWidth / 22 * 17));
                        this.resizeImage(new File(pngPath), 180, 140);
                     } else {
                        this.resizeImage(new File(pngPath), 512, 256);
                        cropImage(pngPath, new Rectangle(0, 0, 179, 141));
                     }

                     int blankWidth = 512;
                     int blankHeight = 216;
                     int capeWidth = 180;
                     int capeHeight = 140;
                     BufferedImage blankImage = new BufferedImage(blankWidth, blankHeight, 2);
                     BufferedImage capeImage = ImageIO.read(new File(pngPath));
                     Image resizedCape = capeImage.getScaledInstance(capeWidth, capeHeight, 4);
                     Graphics2D g2d = blankImage.createGraphics();
                     g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                     g2d.drawImage(resizedCape, 0, 0, (ImageObserver)null);
                     g2d.dispose();
                     ByteArrayOutputStream baos = new ByteArrayOutputStream();
                     ImageIO.write(blankImage, "png", baos);
                     CustomSkinManager.getOrCreateLunarCapeTexture(path.getFileName().toString().split("\\.")[0], ByteBuffer.wrap(baos.toByteArray()));
                  }
               } catch (Exception var16) {
                  Constants.LOG.error("Error loading lunar cape: {} {}", path.getFileName().toString(), var16);
               }

               CustomSkinManager.createLunarNBTCache();
            });
         } catch (Exception e) {
            Constants.LOG.error("Directory not found: {}", dir, e);
         }
      }

   }

   public void resizeImage(File file, int targetWidth, int targetHeight) throws IOException {
      BufferedImage originalImage = ImageIO.read(file);
      BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, 1);
      Graphics2D graphics2D = resizedImage.createGraphics();
      graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
      graphics2D.drawImage(originalImage, 0, 0, targetWidth, targetHeight, (ImageObserver)null);
      graphics2D.dispose();
      ImageIO.write(resizedImage, "png", file);
   }

   public static void cropImage(String filePath, Rectangle rect) {
      BufferedImage src = null;

      try {
         src = ImageIO.read(new File(filePath));
         BufferedImage dest = src.getSubimage(0, 0, rect.width, rect.height);
         ImageIO.write(dest, "png", new File(filePath));
      } catch (IOException var4) {
      }

   }

   public static void convertWebPToPNG(String inputFilePath, String outputFilePath) {
      try {
         BufferedImage input = ImageIO.read(new File(inputFilePath));
         ImageIO.write(input, "png", new File(outputFilePath));
      } catch (Exception var3) {
      }

   }
}