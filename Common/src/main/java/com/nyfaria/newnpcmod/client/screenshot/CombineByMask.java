package com.nyfaria.newnpcmod.client.screenshot;

import marvin.gui.MarvinAttributesPanel;
import marvin.image.MarvinImage;
import marvin.image.MarvinImageMask;
import marvin.plugin.MarvinAbstractImagePlugin;
import marvin.util.MarvinAttributes;

public class CombineByMask extends MarvinAbstractImagePlugin {
    MarvinAttributes attributes;
    MarvinImage combinationImage;
    private int xi = 0;
    private int yi = 0;

    public CombineByMask() {
    }

    public void load() {
        this.attributes = this.getAttributes();
        this.attributes.set("xi", this.xi);
        this.attributes.set("yi", this.yi);
    }

    public MarvinAttributesPanel getAttributesPanel() {
        return null;
    }

    public void process(MarvinImage imageIn, MarvinImage imageOut, MarvinAttributes attributesOut, MarvinImageMask mask, boolean previewMode) {
        this.xi = (Integer)this.attributes.get("xi");
        this.yi = (Integer)this.attributes.get("yi");
        this.combinationImage = (MarvinImage)this.attributes.get("combinationImage");
        int l_widthCI = this.combinationImage.getWidth();
        int l_heightCI = this.combinationImage.getHeight();

        for(int y = 0; y < imageIn.getHeight(); ++y) {
            for(int x = 0; x < imageIn.getWidth(); ++x) {
                int l_xCI = x - this.xi;
                int l_yCI = y - this.yi;
                if (l_xCI >= 0 && l_xCI < l_widthCI && l_yCI >= 0 && l_yCI < l_heightCI) {
                    if (imageIn.getIntComponent1(x, y) == 255) {
                        imageOut.setIntColor(x, y, 0, 127, 127, 127);
                    } else {
                        imageOut.setIntColor(x, y, this.combinationImage.getIntColor(x, y));
                    }
                } else {
                    imageOut.setIntColor(x, y, imageIn.getIntColor(x, y));
                }
            }
        }

    }
}
