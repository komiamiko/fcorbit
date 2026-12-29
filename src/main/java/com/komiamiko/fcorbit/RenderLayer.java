package com.komiamiko.fcorbit;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class RenderLayer {
	
	public final int n,w,h;
	public final BufferedImage[] images;
	public final Graphics2D[] graphics;
	
	public RenderLayer(int n,int w,int h){
		this.n=n;
		this.w=w;
		this.h=h;
		images = new BufferedImage[n];
		graphics = new Graphics2D[n];
		for(int i=0;i<n;i++){
			BufferedImage img = images[i] = new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = graphics[i] = img.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		}
	}
	
	/** Prepare an empty, untransformed set of planes for the next pass. */
	static RenderLayer prepare(RenderLayer layer,int n,int w,int h){
		if(layer==null)return new RenderLayer(n,w,h);
		if(layer.n!=n||layer.w!=w||layer.h!=h){
			layer.dispose();
			return new RenderLayer(n,w,h);
		}
		for(Graphics2D g:layer.graphics){
			g.setTransform(new AffineTransform());
			g.setClip(null);
			g.setComposite(AlphaComposite.Clear);
			g.fillRect(0,0,w,h);
			g.setComposite(AlphaComposite.SrcOver);
		}
		return layer;
	}

	void dispose(){
		for(Graphics2D g:graphics)g.dispose();
		for(BufferedImage img:images)img.flush();
	}

	public void renderTo(Graphics2D g){
		for(BufferedImage img:images){
			g.drawImage(img, 0, 0, null);
		}
	}
	
	public void translate(double x,double y){
		for(int i=0;i<n;i++){
			graphics[i].translate(x, y);
		}
	}
	
	public void rotate(double r){
		for(int i=0;i<n;i++){
			graphics[i].rotate(r);
		}
	}
	
	public void scale(double x,double y){
		for(int i=0;i<n;i++){
			graphics[i].scale(x, y);
		}
	}

}
