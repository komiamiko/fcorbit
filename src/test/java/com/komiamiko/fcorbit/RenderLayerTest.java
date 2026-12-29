package com.komiamiko.fcorbit;

import com.komiamiko.fcorbit.document.FCObj;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.BitSet;
import javax.swing.SwingUtilities;

/** Standalone regression checks. Run this class with -Djava.awt.headless=true. */
public class RenderLayerTest {
	public static void main(String[] args) throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			reusesAndClearsPlanes();
			repaintsWhenPreviewChanges();
		});
	}

	private static void reusesAndClearsPlanes(){
		RenderLayer layer = RenderLayer.prepare(null,2,48,32);
		BufferedImage[] original = layer.images.clone();
		for(Graphics2D g:layer.graphics){
			g.setColor(Color.RED);
			g.fillRect(0,0,48,32);
			g.translate(12,7);
			g.scale(2,3);
		}
		layer = RenderLayer.prepare(layer,2,48,32);
		for(int i=0;i<2;i++){
			check(layer.images[i]==original[i], "allocated another pixel buffer");
			check(layer.images[i].getRGB(0,0)==0, "old pixels survived");
			check(layer.graphics[i].getTransform().isIdentity(), "transform leaked");
			layer.graphics[i].setColor(Color.BLUE);
			layer.graphics[i].fillRect(0,0,1,1);
			check(layer.images[i].getRGB(0,0)==Color.BLUE.getRGB(), "drawing still clears pixels");
		}
		layer = RenderLayer.prepare(layer,2,40,24);
		check(layer.images[0].getWidth()==40&&layer.images[0].getHeight()==24, "resize ignored");
		layer.dispose();
	}

	private static void repaintsWhenPreviewChanges(){
		class View extends GraphicEditorPane {
			int repaints;
			@Override public void repaint(){ repaints++; }
		}
		View view = new View();
		view.setSize(100,100);
		view.objDoc = new ArrayList<>();
		view.objSel = new BitSet();
		FCObj obj = new FCObj();
		obj.type = "StaticRect";
		obj.w = obj.h = 40;
		obj.setLineNumber(0,0);
		view.objDoc.add(obj);
		view.repaints = 0;
		move(view,0);
		move(view,1);
		check(view.repaints==0, "redrew an unchanged empty selection");
		move(view,50);
		move(view,51);
		check(view.repaints==1&&view.objSel.get(0), "hover preview not coalesced");
		move(view,90);
		check(view.repaints==2&&view.objSel.isEmpty(), "preview did not clear");
	}

	private static void move(GraphicEditorPane view,int x){
		view.command.mouseMoved(new MouseEvent(view,MouseEvent.MOUSE_MOVED,0,0,x,50,0,false));
	}

	private static void check(boolean ok,String message){
		if(!ok)throw new AssertionError(message);
	}
}
