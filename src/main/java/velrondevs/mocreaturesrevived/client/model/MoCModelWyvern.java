package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityWyvern;

public class MoCModelWyvern<T extends Entity> extends MoCModel<T> {

    MoCModelPart back4;
    MoCModelPart back3;
    MoCModelPart back2;
    MoCModelPart back1;
    MoCModelPart Tail;
    MoCModelPart tail1;
    MoCModelPart tail2;
    MoCModelPart tail3;
    MoCModelPart tail4;
    MoCModelPart tail5;
    MoCModelPart chest;
    MoCModelPart headplate;
    MoCModelPart neckplate3;
    MoCModelPart neck3;
    MoCModelPart neckplate2;
    MoCModelPart neck2;
    MoCModelPart neckplate1;
    MoCModelPart neck1;
    MoCModelPart rightupleg;
    MoCModelPart rightmidleg;
    MoCModelPart rightlowleg;
    MoCModelPart rightfoot;
    MoCModelPart leftupleg;
    MoCModelPart leftmidleg;
    MoCModelPart leftlowleg;
    MoCModelPart leftupjaw;
    MoCModelPart rightupjaw;
    MoCModelPart righteyesock;
    MoCModelPart lefteyesock;
    MoCModelPart beak;
    MoCModelPart snout;
    MoCModelPart torso;
    MoCModelPart rightshoulder;
    MoCModelPart leftshoulder;
    MoCModelPart leftfoot;
    MoCModelPart righttoe3;
    MoCModelPart righttoe2;
    MoCModelPart righttoe1;
    MoCModelPart rightclaw1;
    MoCModelPart rightclaw2;
    MoCModelPart rightclaw3;
    MoCModelPart lefttoe3;
    MoCModelPart lefttoe2;
    MoCModelPart lefttoe1;
    MoCModelPart leftclaw1;
    MoCModelPart leftclaw2;
    MoCModelPart leftclaw3;
    MoCModelPart head;
    MoCModelPart Jaw;
    MoCModelPart saddle;
    MoCModelPart mouthrod;
    MoCModelPart controlrope1;
    MoCModelPart controlrope2;
    MoCModelPart storage;
    MoCModelPart helmetstrap1;
    MoCModelPart helmetstrap2;
    MoCModelPart leftspine1;
    MoCModelPart leftspine2;
    MoCModelPart leftspine3;
    MoCModelPart leftearskin;
    MoCModelPart rightspine3;
    MoCModelPart rightspine2;
    MoCModelPart rightspine1;
    MoCModelPart rightearskin;
    MoCModelPart chestbelt;
    MoCModelPart stomachbelt;
    MoCModelPart ironhelmethorn1;
    MoCModelPart ironhelmethorn2;
    MoCModelPart ironhelmet;
    MoCModelPart ironhelmetsnout;
    MoCModelPart ironrightlegarmor;
    MoCModelPart ironleftlegarmor;
    MoCModelPart ironchestarmor;
    MoCModelPart ironrightshoulderpad;
    MoCModelPart ironleftshoulderpad;
    MoCModelPart goldleftshoulder;
    MoCModelPart goldchestarmor;
    MoCModelPart goldrightshoulder;
    MoCModelPart goldleftlegarmor;
    MoCModelPart goldrightlegarmor;
    MoCModelPart goldhelmethorn1;
    MoCModelPart goldhelmethorn2;
    MoCModelPart goldhelmet;
    MoCModelPart goldhelmetsnout;
    MoCModelPart diamondleftshoulder;
    MoCModelPart diamondrightshoulder;
    MoCModelPart diamondchestarmor;
    MoCModelPart diamondleftlegarmor;
    MoCModelPart diamondrightlegarmor;
    MoCModelPart diamondhelmet;
    MoCModelPart diamondhelmethorn2;
    MoCModelPart diamondhelmethorn1;
    MoCModelPart diamondhelmetsnout;
    MoCModelPart rightfing1a;
    MoCModelPart rightfing2a;
    MoCModelPart rightfing3a;
    MoCModelPart rightfing1b;
    MoCModelPart rightfing2b;
    MoCModelPart rightfing3b;
    MoCModelPart leftfing3a;
    MoCModelPart leftfing2a;
    MoCModelPart leftfing1a;
    MoCModelPart leftfing3b;
    MoCModelPart leftfing2b;
    MoCModelPart leftfing1b;
    MoCModelPart leftlowarm;
    MoCModelPart rightlowarm;
    MoCModelPart rightuparm;
    MoCModelPart leftuparm;
    MoCModelPart LeftWing;
    MoCModelPart RightWing;
    MoCModelPart MainHead;

    MoCModelPart leftwingflap1;
    MoCModelPart leftwingflap2;
    MoCModelPart leftwingflap3;

    MoCModelPart rightwingflap1;
    MoCModelPart rightwingflap2;
    MoCModelPart rightwingflap3;

    private float radianF = 57.29578F;

    private boolean isRidden;
    private boolean isChested;
    private boolean isSaddled;
    private boolean flapwings;
    private boolean onAir;
    private boolean diving;
    private boolean isSitting;
    private boolean isGhost;
    private int openMouth;

    public MoCModelWyvern() {
        this.textureWidth = 128;
        this.textureHeight = 256;

        //tail
        this.Tail = new MoCModelPart(this);
        this.Tail.setRotationPoint(0F, 0F, 0F);

        this.back1 = new MoCModelPart(this, 92, 0);
        this.back1.addBox(-3F, -2F, -12F, 6, 2, 12);
        this.back1.setRotationPoint(0F, 0F, 0F);

        this.tail1 = new MoCModelPart(this, 0, 22);
        this.tail1.addBox(-4F, 0F, 0F, 8, 8, 10);
        this.tail1.setRotationPoint(0F, 0F, 0F);
        this.Tail.addChild(this.tail1);

        this.back2 = new MoCModelPart(this, 100, 14);
        this.back2.addBox(-2F, -2F, 0F, 4, 2, 10);
        this.back2.setRotationPoint(0F, 0F, 0F);
        this.tail1.addChild(this.back2);

        this.tail2 = new MoCModelPart(this, 0, 40);
        this.tail2.addBox(-3F, 0F, 0F, 6, 6, 9);
        this.tail2.setRotationPoint(0F, 0F, 10F);
        this.tail1.addChild(this.tail2);

        this.back3 = new MoCModelPart(this, 104, 26);
        this.back3.addBox(-1.5F, -2F, 0F, 3, 2, 9);
        this.back3.setRotationPoint(0F, 0F, 0F);
        this.tail2.addChild(this.back3);

        this.tail3 = new MoCModelPart(this, 0, 55);
        this.tail3.addBox(-2F, 0F, 0F, 4, 5, 8);
        this.tail3.setRotationPoint(0F, 0F, 8F);
        this.tail2.addChild(this.tail3);

        this.back4 = new MoCModelPart(this, 108, 37);
        this.back4.addBox(-1F, -2F, 0F, 2, 2, 8);
        this.back4.setRotationPoint(0F, 0F, 0F);
        this.tail3.addChild(this.back4);

        this.tail4 = new MoCModelPart(this, 0, 68);
        this.tail4.addBox(-1F, 0F, 0F, 2, 5, 7);
        this.tail4.setRotationPoint(0F, -1F, 7F);
        this.tail3.addChild(this.tail4);

        this.tail5 = new MoCModelPart(this, 0, 80);
        this.tail5.addBox(-0.5F, 0F, 0F, 1, 3, 7);
        this.tail5.setRotationPoint(0F, 1F, 6F);
        this.tail4.addChild(this.tail5);

        this.chest = new MoCModelPart(this, 44, 0);
        this.chest.addBox(-4.5F, 2.7F, -13F, 9, 10, 4);
        this.chest.setRotationPoint(0F, 0F, 0F);
        setRotation(this.chest, -0.2602503F, 0F, 0F);

        this.neckplate3 = new MoCModelPart(this, 112, 64);
        this.neckplate3.addBox(-2F, -2F, -2F, 4, 2, 4);
        this.neckplate3.setRotationPoint(0F, 0F, -12F);
        setRotation(this.neckplate3, -0.669215F, 0F, 0F);

        this.neck3 = new MoCModelPart(this, 100, 113);
        this.neck3.addBox(-3F, 0F, -2F, 6, 7, 8);
        this.neck3.setRotationPoint(0F, 0F, -12F);
        setRotation(this.neck3, -0.669215F, 0F, 0F);

        //head
        this.MainHead = new MoCModelPart(this);
        this.MainHead.setRotationPoint(0F, 3F, -15F);

        this.neck2 = new MoCModelPart(this, 102, 99);
        this.neck2.addBox(-2.5F, -3F, -8F, 5, 6, 8);
        //neck2.addBox(-2.5F, -3F, -4F, 5, 6, 8);
        this.neck2.setRotationPoint(0F, 0F, 0F);
        //setRotation(neck2, -66F/radianF, 0F, 0F);
        this.MainHead.addChild(this.neck2);

        this.neckplate2 = new MoCModelPart(this, 106, 54);
        this.neckplate2.addBox(-1.5F, -2F, -8F, 3, 2, 8);
        this.neckplate2.setRotationPoint(0F, -3F, 0F);
        this.neck2.addChild(this.neckplate2);

        this.neck1 = new MoCModelPart(this, 104, 85);
        this.neck1.addBox(-2F, -3F, -8F, 4, 6, 8);
        //neck1.addBox(-2F, -3F, -4F, 4, 6, 8);
        this.neck1.setRotationPoint(0F, -0.5F, -5.5F);
        //setRotation(neck1, 30F/radianF, 0F, 0F);
        this.neck2.addChild(this.neck1);

        this.neckplate1 = new MoCModelPart(this, 80, 108);
        this.neckplate1.addBox(-1F, -2F, -8F, 2, 2, 8);
        this.neckplate1.setRotationPoint(0F, -3F, 0F);
        this.neck1.addChild(this.neckplate1);

        this.head = new MoCModelPart(this, 98, 70);
        this.head.addBox(-3.5F, -3.5F, -8F, 7, 7, 8);
        this.head.setRotationPoint(0F, 0F, -7F);
        //setRotation(head, 45F/radianF, 0F, 0F);
        this.neck1.addChild(this.head);

        this.snout = new MoCModelPart(this, 72, 70);
        this.snout.addBox(-2F, -1.5F, -9F, 4, 3, 9);
        this.snout.setRotationPoint(0F, -1.5F, -8F);
        setRotation(this.snout, 2F / this.radianF, 0F, 0F);
        this.head.addChild(this.snout);

        this.headplate = new MoCModelPart(this, 80, 118);
        this.headplate.addBox(-1F, -1F, -4F, 2, 2, 8);
        this.headplate.setRotationPoint(0F, -3F, -1F);
        setRotation(this.headplate, 10F / this.radianF, 0F, 0F);
        this.head.addChild(this.headplate);

        this.beak = new MoCModelPart(this, 60, 85);
        this.beak.addBox(-1.5F, -2.5F, -1.5F, 3, 5, 3);
        this.beak.setRotationPoint(0F, 0.8F, -8.0F);
        setRotation(this.beak, -6F / this.radianF, 45F / this.radianF, -6F / this.radianF);
        this.snout.addChild(this.beak);

        this.righteyesock = new MoCModelPart(this, 70, 108);
        this.righteyesock.addBox(0F, 0F, 0F, 1, 2, 4);
        this.righteyesock.setRotationPoint(-3.5F, -2.5F, -8F);
        this.head.addChild(this.righteyesock);

        this.lefteyesock = new MoCModelPart(this, 70, 114);
        this.lefteyesock.addBox(0F, 0F, 0F, 1, 2, 4);
        this.lefteyesock.setRotationPoint(2.5F, -2.5F, -8F);
        this.head.addChild(this.lefteyesock);

        this.Jaw = new MoCModelPart(this, 72, 82);
        this.Jaw.addBox(-2F, -1F, -9F, 4, 2, 9);
        this.Jaw.setRotationPoint(0F, 2.5F, -7.5F);
        setRotation(this.Jaw, -10F / this.radianF, 0F, 0F);
        this.head.addChild(this.Jaw);

        this.leftupjaw = new MoCModelPart(this, 42, 93);
        this.leftupjaw.addBox(-1F, -1F, -6.5F, 2, 2, 13);
        this.leftupjaw.setRotationPoint(2F, 0F, -10.5F);
        setRotation(this.leftupjaw, -10F / this.radianF, 10F / this.radianF, 0F);
        this.head.addChild(this.leftupjaw);

        this.rightupjaw = new MoCModelPart(this, 72, 93);
        this.rightupjaw.addBox(-1F, -1F, -6.5F, 2, 2, 13);
        this.rightupjaw.setRotationPoint(-2F, 0F, -10.5F);
        setRotation(this.rightupjaw, -10F / this.radianF, -10F / this.radianF, 0F);
        this.head.addChild(this.rightupjaw);

        this.mouthrod = new MoCModelPart(this, 104, 50);
        this.mouthrod.addBox(-5F, -1F, -1F, 10, 2, 2);
        this.mouthrod.setRotationPoint(0F, 1F, -8F);
        this.head.addChild(this.mouthrod);

        this.helmetstrap1 = new MoCModelPart(this, 32, 146);
        this.helmetstrap1.addBox(-4F, -2F, 0F, 8, 4, 1);
        this.helmetstrap1.setRotationPoint(0F, 2F, -7.5F);
        this.head.addChild(this.helmetstrap1);

        this.helmetstrap2 = new MoCModelPart(this, 32, 141);
        this.helmetstrap2.addBox(-4F, -2F, 0F, 8, 4, 1);
        this.helmetstrap2.setRotationPoint(0F, 2F, -3.5F);
        this.head.addChild(this.helmetstrap2);

        this.controlrope1 = new MoCModelPart(this, 66, 43);
        this.controlrope1.addBox(0F, -2F, 0F, 0, 4, 23);
        this.controlrope1.setRotationPoint(4.5F, 1F, 0F);
        this.mouthrod.addChild(this.controlrope1);

        this.controlrope2 = new MoCModelPart(this, 66, 43);
        this.controlrope2.addBox(0F, -2F, 0F, 0, 4, 23);
        this.controlrope2.setRotationPoint(-4.5F, 1F, 0F);
        this.mouthrod.addChild(this.controlrope2);

        this.rightearskin = new MoCModelPart(this, 112, 201);
        this.rightearskin.addBox(0F, -4F, 0F, 0, 8, 8);
        this.rightearskin.setRotationPoint(-3F, -0.5F, 0F);
        this.head.addChild(this.rightearskin);

        this.leftearskin = new MoCModelPart(this, 96, 201);
        this.leftearskin.addBox(0F, -4F, 0F, 0, 8, 8);
        this.leftearskin.setRotationPoint(3F, -0.5F, 0F);
        this.head.addChild(this.leftearskin);

        this.rightspine1 = new MoCModelPart(this, 50, 141);
        this.rightspine1.addBox(-0.5F, -1F, 0F, 1, 2, 8);
        this.rightspine1.setRotationPoint(0F, -2F, 0F);
        setRotation(this.rightspine1, 15F / this.radianF, 0F, 0F);
        this.rightearskin.addChild(this.rightspine1);

        this.rightspine2 = new MoCModelPart(this, 50, 141);
        this.rightspine2.addBox(-0.5F, -1F, 0F, 1, 2, 8);
        this.rightspine2.setRotationPoint(0F, 0F, 0F);
        //setRotation(rightspine2, 0F, 0F, 0F);
        this.rightearskin.addChild(this.rightspine2);

        this.rightspine3 = new MoCModelPart(this, 50, 141);
        this.rightspine3.addBox(-0.5F, -1F, 0F, 1, 2, 8);
        this.rightspine3.setRotationPoint(0F, 2F, 0F);
        setRotation(this.rightspine3, -15F / this.radianF, 0F, 0F);
        this.rightearskin.addChild(this.rightspine3);

        this.leftspine1 = new MoCModelPart(this, 68, 141);
        this.leftspine1.addBox(-0.5F, -1F, 0F, 1, 2, 8);
        this.leftspine1.setRotationPoint(0F, -2F, 0F);
        setRotation(this.leftspine1, 15F / this.radianF, 0F, 0F);
        this.leftearskin.addChild(this.leftspine1);

        this.leftspine2 = new MoCModelPart(this, 68, 141);
        this.leftspine2.addBox(-0.5F, -1F, 0F, 1, 2, 8);
        this.leftspine2.setRotationPoint(0F, 0F, 0F);
        this.leftearskin.addChild(this.leftspine2);

        this.leftspine3 = new MoCModelPart(this, 68, 141);
        this.leftspine3.addBox(-0.5F, -1F, 0F, 1, 2, 8);
        this.leftspine3.setRotationPoint(0F, 2F, 0F);
        setRotation(this.leftspine3, -15F / this.radianF, 0F, 0F);
        this.leftearskin.addChild(this.leftspine3);

        //helmet
        this.ironhelmethorn1 = new MoCModelPart(this, 106, 139);
        this.ironhelmethorn1.addBox(-1.5F, -1.5F, 0F, 3, 3, 8);
        this.ironhelmethorn1.setRotationPoint(-0.5F, 0F, 0.1F);
        this.leftspine1.addChild(this.ironhelmethorn1);

        this.ironhelmethorn2 = new MoCModelPart(this, 106, 128);
        this.ironhelmethorn2.addBox(-1.5F, -1.5F, 0F, 3, 3, 8);
        this.ironhelmethorn2.setRotationPoint(0.5F, 0F, 0.1F);
        this.rightspine1.addChild(this.ironhelmethorn2);

        this.ironhelmet = new MoCModelPart(this, 32, 128);
        this.ironhelmet.addBox(-4F, -4F, -9F, 8, 4, 9);
        this.ironhelmet.setRotationPoint(0F, 0F, 0F);
        this.head.addChild(this.ironhelmet);

        this.ironhelmetsnout = new MoCModelPart(this, 0, 144);
        this.ironhelmetsnout.addBox(-2.5F, -2F, -7F, 5, 2, 7);
        this.ironhelmetsnout.setRotationPoint(0F, 0F, -1F);
        this.snout.addChild(this.ironhelmetsnout);

        this.goldhelmethorn1 = new MoCModelPart(this, 106, 161);
        this.goldhelmethorn1.addBox(-1.5F, -1.5F, 0F, 3, 3, 8);
        this.goldhelmethorn1.setRotationPoint(-0.5F, 0F, 0.1F);
        this.leftspine1.addChild(this.goldhelmethorn1);

        this.goldhelmethorn2 = new MoCModelPart(this, 106, 150);
        this.goldhelmethorn2.addBox(-1.5F, -1.5F, 0F, 3, 3, 8);
        this.goldhelmethorn2.setRotationPoint(0.5F, 0F, 0.1F);
        this.rightspine1.addChild(this.goldhelmethorn2);

        this.goldhelmet = new MoCModelPart(this, 94, 226);
        this.goldhelmet.addBox(-4F, -4F, -9F, 8, 4, 9);
        this.goldhelmet.setRotationPoint(0F, 0F, 0F);
        this.head.addChild(this.goldhelmet);

        this.goldhelmetsnout = new MoCModelPart(this, 71, 235);
        this.goldhelmetsnout.addBox(-2.5F, -2F, -7F, 5, 2, 7);
        this.goldhelmetsnout.setRotationPoint(0F, 0F, -1F);
        this.snout.addChild(this.goldhelmetsnout);

        this.diamondhelmet = new MoCModelPart(this, 23, 226);
        this.diamondhelmet.addBox(-4F, -4F, -9F, 8, 4, 9);
        this.diamondhelmet.setRotationPoint(0F, 0F, 0F);
        this.head.addChild(this.diamondhelmet);

        this.diamondhelmethorn2 = new MoCModelPart(this, 49, 234);
        this.diamondhelmethorn2.addBox(-1.5F, -1.5F, 0F, 3, 3, 8);
        this.diamondhelmethorn2.setRotationPoint(0.5F, 0F, 0.1F);
        this.rightspine1.addChild(this.diamondhelmethorn2);

        this.diamondhelmethorn1 = new MoCModelPart(this, 49, 245);
        this.diamondhelmethorn1.addBox(-1.5F, -1.5F, 0F, 3, 3, 8);
        this.diamondhelmethorn1.setRotationPoint(-0.5F, 0F, 0.1F);
        this.leftspine1.addChild(this.diamondhelmethorn1);

        this.diamondhelmetsnout = new MoCModelPart(this, 0, 235);
        this.diamondhelmetsnout.addBox(-2.5F, -2F, -7F, 5, 2, 7);
        this.diamondhelmetsnout.setRotationPoint(0F, 0F, -1F);
        this.snout.addChild(this.diamondhelmetsnout);

        this.torso = new MoCModelPart(this, 0, 0);
        this.torso.addBox(-5F, 0F, -12F, 10, 10, 12);
        this.torso.setRotationPoint(0F, 0F, 0F);

        this.saddle = new MoCModelPart(this, 38, 70);
        this.saddle.addBox(-3.5F, -2.5F, -8F, 7, 3, 10);
        this.saddle.setRotationPoint(0F, 0F, 0F);

        this.rightshoulder = new MoCModelPart(this, 42, 83);
        this.rightshoulder.addBox(-6F, 1F, -12.5F, 4, 5, 5);
        this.rightshoulder.setRotationPoint(0F, 0F, 0F);
        setRotation(this.rightshoulder, -0.2617994F, 0F, 0F);

        this.leftshoulder = new MoCModelPart(this, 24, 83);
        this.leftshoulder.addBox(2F, 1F, -12.5F, 4, 5, 5);
        this.leftshoulder.setRotationPoint(0F, 0F, 0F);
        setRotation(this.leftshoulder, -0.2617994F, 0F, 0F);

        //left wing
        this.LeftWing = new MoCModelPart(this);
        this.LeftWing.setRotationPoint(4F, 1F, -11F);

        this.leftuparm = new MoCModelPart(this, 44, 14);
        this.leftuparm.addBox(0F, -2F, -2F, 10, 4, 4);
        this.leftuparm.setRotationPoint(0F, 0F, 0F);
        setRotation(this.leftuparm, 0F, -10F / this.radianF, 0F);
        this.LeftWing.addChild(this.leftuparm);

        this.leftlowarm = new MoCModelPart(this, 72, 14);
        this.leftlowarm.addBox(0F, -2F, -2F, 10, 4, 4);
        this.leftlowarm.setRotationPoint(9F, 0F, 0F);
        setRotation(this.leftlowarm, 0F, 10F / this.radianF, 0F);
        this.leftuparm.addChild(this.leftlowarm);

        this.leftfing1a = new MoCModelPart(this, 52, 30);
        this.leftfing1a.addBox(0F, 0F, -1F, 2, 15, 2);
        this.leftfing1a.setRotationPoint(9F, 1F, 0F);
        setRotation(this.leftfing1a, 90F / this.radianF, 70F / this.radianF, 0F);
        this.leftlowarm.addChild(this.leftfing1a);

        this.leftfing1b = new MoCModelPart(this, 52, 47);
        this.leftfing1b.addBox(0F, 0F, -1F, 2, 10, 2);
        this.leftfing1b.setRotationPoint(0F, 14F, 0F);
        setRotation(this.leftfing1b, 0F, 0F, 35F / this.radianF);
        this.leftfing1a.addChild(this.leftfing1b);

        this.leftfing2a = new MoCModelPart(this, 44, 30);
        this.leftfing2a.addBox(-1F, 0F, 0F, 2, 15, 2);
        this.leftfing2a.setRotationPoint(9F, 1F, 0F);
        setRotation(this.leftfing2a, 90F / this.radianF, 35F / this.radianF, 0F);
        this.leftlowarm.addChild(this.leftfing2a);

        this.leftfing2b = new MoCModelPart(this, 44, 47);
        this.leftfing2b.addBox(-1F, 0F, 0F, 2, 10, 2);
        this.leftfing2b.setRotationPoint(0F, 14F, 0F);
        setRotation(this.leftfing2b, 0F, 0F, 30F / this.radianF);
        this.leftfing2a.addChild(this.leftfing2b);

        this.leftfing3a = new MoCModelPart(this, 36, 30);
        this.leftfing3a.addBox(-1F, 0F, 1F, 2, 15, 2);
        this.leftfing3a.setRotationPoint(9F, 1F, 0F);
        setRotation(this.leftfing3a, 90F / this.radianF, -5F / this.radianF, 0F);
        this.leftlowarm.addChild(this.leftfing3a);

        this.leftfing3b = new MoCModelPart(this, 36, 47);
        this.leftfing3b.addBox(-1F, 0F, 1F, 2, 10, 2);
        this.leftfing3b.setRotationPoint(0F, 14F, 0F);
        setRotation(this.leftfing3b, 0F, 0F, 30F / this.radianF);
        this.leftfing3a.addChild(this.leftfing3b);

        this.leftwingflap1 = new MoCModelPart(this, 74, 153);
        this.leftwingflap1.addBox(3.5F, -3F, 0.95F, 14, 24, 0);
        this.leftwingflap1.setRotationPoint(0F, 0F, 0F);
        setRotation(this.leftwingflap1, 0F, 0F, 70F / this.radianF);
        this.leftfing1a.addChild(this.leftwingflap1);

        this.leftwingflap2 = new MoCModelPart(this, 36, 153);
        this.leftwingflap2.addBox(-7F, 1.05F, 1.05F, 19, 24, 0);
        this.leftwingflap2.setRotationPoint(0F, 0F, 0F);
        setRotation(this.leftwingflap2, 0F, 0F, 40F / this.radianF);
        this.leftfing2a.addChild(this.leftwingflap2);

        this.leftwingflap3 = new MoCModelPart(this, 0, 153);
        this.leftwingflap3.addBox(-17.5F, 1F, 1.1F, 18, 24, 0);
        this.leftwingflap3.setRotationPoint(0F, 0F, 0F);
        this.leftfing3a.addChild(this.leftwingflap3);

        //right wing
        this.RightWing = new MoCModelPart(this);
        this.RightWing.setRotationPoint(-4F, 1F, -11F);

        this.rightuparm = new MoCModelPart(this, 44, 22);
        this.rightuparm.addBox(-10F, -2F, -2F, 10, 4, 4);
        this.rightuparm.setRotationPoint(0F, 0F, 0F);
        setRotation(this.rightuparm, 0F, 10F / this.radianF, 0F);
        this.RightWing.addChild(this.rightuparm);

        this.rightlowarm = new MoCModelPart(this, 72, 22);
        this.rightlowarm.addBox(-10F, -2F, -2F, 10, 4, 4);
        this.rightlowarm.setRotationPoint(-9F, 0F, 0F);
        setRotation(this.rightlowarm, 0F, -10F / this.radianF, 0F);
        this.rightuparm.addChild(this.rightlowarm);

        this.rightfing1a = new MoCModelPart(this, 36, 30);
        this.rightfing1a.addBox(-1F, 0F, -1F, 2, 15, 2);
        this.rightfing1a.setRotationPoint(-9F, 1F, -1F);
        setRotation(this.rightfing1a, 90F / this.radianF, -70F / this.radianF, 0F);
        this.rightlowarm.addChild(this.rightfing1a);

        this.rightfing1b = new MoCModelPart(this, 36, 47);
        this.rightfing1b.addBox(-1F, 0F, -1F, 2, 10, 2);
        this.rightfing1b.setRotationPoint(0F, 14F, 0F);
        setRotation(this.rightfing1b, 0F, 0F, -35F / this.radianF);
        this.rightfing1a.addChild(this.rightfing1b);

        this.rightwingflap1 = new MoCModelPart(this, 74, 177);
        this.rightwingflap1.addBox(-17.5F, -3F, 0.95F, 14, 24, 0);
        this.rightwingflap1.setRotationPoint(0F, 0F, 0F);
        setRotation(this.rightwingflap1, 0F, 0F, -70F / this.radianF);
        this.rightfing1a.addChild(this.rightwingflap1);

        this.rightfing2a = new MoCModelPart(this, 44, 30);
        this.rightfing2a.addBox(-1F, 0F, 0F, 2, 15, 2);
        this.rightfing2a.setRotationPoint(-9F, 1F, 0F);
        setRotation(this.rightfing2a, 90F / this.radianF, -35F / this.radianF, 0F);
        this.rightlowarm.addChild(this.rightfing2a);

        this.rightfing2b = new MoCModelPart(this, 44, 47);
        this.rightfing2b.addBox(-1F, 0F, 0F, 2, 10, 2);
        this.rightfing2b.setRotationPoint(0F, 14F, 0F);
        setRotation(this.rightfing2b, 0F, 0F, -30F / this.radianF);
        this.rightfing2a.addChild(this.rightfing2b);

        this.rightwingflap2 = new MoCModelPart(this, 36, 177);
        this.rightwingflap2.addBox(-19F, 1.05F, 1.05F, 19, 24, 0);
        this.rightwingflap2.setRotationPoint(0F, 0F, 0F);
        setRotation(this.rightwingflap2, 0F, 0F, -40F / this.radianF);
        this.rightfing2a.addChild(this.rightwingflap2);

        this.rightfing3a = new MoCModelPart(this, 52, 30);
        this.rightfing3a.addBox(-1F, 0F, 1F, 2, 15, 2);
        this.rightfing3a.setRotationPoint(-9F, 1F, 0F);
        setRotation(this.rightfing3a, 90F / this.radianF, 5F / this.radianF, 0F);
        this.rightlowarm.addChild(this.rightfing3a);

        this.rightfing3b = new MoCModelPart(this, 52, 47);
        this.rightfing3b.addBox(-1F, 0F, 1F, 2, 10, 2);
        this.rightfing3b.setRotationPoint(0F, 14F, 0F);
        setRotation(this.rightfing3b, 0F, 0F, -30F / this.radianF);
        this.rightfing3a.addChild(this.rightfing3b);

        this.rightwingflap3 = new MoCModelPart(this, 0, 177);
        this.rightwingflap3.addBox(-0.5F, 1F, 1.1F, 18, 24, 0);
        this.rightwingflap3.setRotationPoint(0F, 0F, 0F);
        this.rightfing3a.addChild(this.rightwingflap3);

        //legs
        this.leftupleg = new MoCModelPart(this, 0, 111);
        this.leftupleg.addBox(-2F, -3F, -3F, 4, 10, 7);
        this.leftupleg.setRotationPoint(5F, 6F, -5F);
        setRotation(this.leftupleg, -25F / this.radianF, 0F, 0F);

        this.leftmidleg = new MoCModelPart(this, 0, 102);
        this.leftmidleg.addBox(-1.5F, -2F, 0F, 3, 4, 5);
        this.leftmidleg.setRotationPoint(0F, 5F, 4F);
        this.leftupleg.addChild(this.leftmidleg);

        this.leftlowleg = new MoCModelPart(this, 0, 91);
        this.leftlowleg.addBox(-1.5F, 0F, -1.5F, 3, 8, 3);
        this.leftlowleg.setRotationPoint(0F, 2F, 3.5F);
        this.leftmidleg.addChild(this.leftlowleg);

        this.leftfoot = new MoCModelPart(this, 44, 121);
        this.leftfoot.addBox(-2F, -1F, -3F, 4, 3, 4);
        this.leftfoot.setRotationPoint(0F, 7F, 0.5F);
        setRotation(this.leftfoot, 25F / this.radianF, 0F, 0F);
        this.leftlowleg.addChild(this.leftfoot);

        this.lefttoe1 = new MoCModelPart(this, 96, 35);
        this.lefttoe1.addBox(-0.5F, -1F, -3F, 1, 2, 3);
        this.lefttoe1.setRotationPoint(-1.5F, 1F, -3F);
        this.leftfoot.addChild(this.lefttoe1);

        this.lefttoe3 = new MoCModelPart(this, 96, 30);
        this.lefttoe3.addBox(-0.5F, -1F, -3F, 1, 2, 3);
        this.lefttoe3.setRotationPoint(1.5F, 1F, -3F);
        this.leftfoot.addChild(this.lefttoe3);

        this.lefttoe2 = new MoCModelPart(this, 84, 30);
        this.lefttoe2.addBox(-1F, -1.5F, -4F, 2, 3, 4);
        this.lefttoe2.setRotationPoint(0F, 0.5F, -3F);
        this.leftfoot.addChild(this.lefttoe2);

        this.leftclaw1 = new MoCModelPart(this, 100, 26);
        this.leftclaw1.addBox(-0.5F, 0F, -0.5F, 1, 2, 1);
        this.leftclaw1.setRotationPoint(0.5F, -0.5F, -2.5F);
        setRotation(this.leftclaw1, -25F / this.radianF, 0F, 0F);
        this.lefttoe1.addChild(this.leftclaw1);

        this.leftclaw2 = new MoCModelPart(this, 100, 26);
        this.leftclaw2.addBox(-0.5F, 0F, -0.5F, 1, 3, 1);
        this.leftclaw2.setRotationPoint(0F, -1F, -3.5F);
        setRotation(this.leftclaw2, -25F / this.radianF, 0F, 0F);
        this.lefttoe2.addChild(this.leftclaw2);

        this.leftclaw3 = new MoCModelPart(this, 100, 26);
        this.leftclaw3.addBox(-0.5F, 0F, -0.5F, 1, 2, 1);
        this.leftclaw3.setRotationPoint(-0.5F, -0.5F, -2.5F);
        setRotation(this.leftclaw3, -25F / this.radianF, 0F, 0F);
        this.lefttoe3.addChild(this.leftclaw3);

        this.ironleftlegarmor = new MoCModelPart(this, 39, 97);
        this.ironleftlegarmor.addBox(-2F, -2.5F, -2F, 4, 5, 4);
        this.ironleftlegarmor.setRotationPoint(0F, 2.5F, 0F);
        this.leftlowleg.addChild(this.ironleftlegarmor);

        this.goldleftlegarmor = new MoCModelPart(this, 112, 181);
        this.goldleftlegarmor.addBox(-2F, -2.5F, -2F, 4, 5, 4);
        this.goldleftlegarmor.setRotationPoint(0F, 2.5F, 0F);
        this.leftlowleg.addChild(this.goldleftlegarmor);

        this.diamondleftlegarmor = new MoCModelPart(this, 43, 215);
        this.diamondleftlegarmor.addBox(-2F, -2.5F, -2F, 4, 5, 4);
        this.diamondleftlegarmor.setRotationPoint(0F, 2.5F, 0F);
        this.leftlowleg.addChild(this.diamondleftlegarmor);

        //right leg
        this.rightupleg = new MoCModelPart(this, 0, 111);
        this.rightupleg.addBox(-2F, -3F, -3F, 4, 10, 7);
        this.rightupleg.setRotationPoint(-5F, 6F, -5F);
        setRotation(this.rightupleg, -25F / this.radianF, 0F, 0F);

        this.rightmidleg = new MoCModelPart(this, 0, 102);
        this.rightmidleg.addBox(-1.5F, -2F, 0F, 3, 4, 5);
        this.rightmidleg.setRotationPoint(0F, 5F, 4F);
        this.rightupleg.addChild(this.rightmidleg);

        this.rightlowleg = new MoCModelPart(this, 0, 91);
        this.rightlowleg.addBox(-1.5F, 0F, -1.5F, 3, 8, 3);
        this.rightlowleg.setRotationPoint(0F, 2F, 3.5F);
        this.rightmidleg.addChild(this.rightlowleg);

        this.rightfoot = new MoCModelPart(this, 44, 121);
        this.rightfoot.addBox(-2F, -1F, -3F, 4, 3, 4);
        this.rightfoot.setRotationPoint(0F, 7F, 0.5F);
        setRotation(this.rightfoot, 25F / this.radianF, 0F, 0F);
        this.rightlowleg.addChild(this.rightfoot);

        this.righttoe1 = new MoCModelPart(this, 96, 35);
        this.righttoe1.addBox(-0.5F, -1F, -3F, 1, 2, 3);
        this.righttoe1.setRotationPoint(-1.5F, 1F, -3F);
        this.rightfoot.addChild(this.righttoe1);

        this.righttoe3 = new MoCModelPart(this, 96, 30);
        this.righttoe3.addBox(-0.5F, -1F, -3F, 1, 2, 3);
        this.righttoe3.setRotationPoint(1.5F, 1F, -3F);
        this.rightfoot.addChild(this.righttoe3);

        this.righttoe2 = new MoCModelPart(this, 84, 30);
        this.righttoe2.addBox(-1F, -1.5F, -4F, 2, 3, 4);
        this.righttoe2.setRotationPoint(0F, 0.5F, -3F);
        this.rightfoot.addChild(this.righttoe2);

        this.rightclaw1 = new MoCModelPart(this, 100, 26);
        this.rightclaw1.addBox(-0.5F, 0F, -0.5F, 1, 2, 1);
        this.rightclaw1.setRotationPoint(0.5F, -0.5F, -2.5F);
        setRotation(this.rightclaw1, -25F / this.radianF, 0F, 0F);
        this.righttoe1.addChild(this.rightclaw1);

        this.rightclaw2 = new MoCModelPart(this, 100, 26);
        this.rightclaw2.addBox(-0.5F, 0F, -0.5F, 1, 3, 1);
        this.rightclaw2.setRotationPoint(0F, -1F, -3.5F);
        setRotation(this.rightclaw2, -25F / this.radianF, 0F, 0F);
        this.righttoe2.addChild(this.rightclaw2);

        this.rightclaw3 = new MoCModelPart(this, 100, 26);
        this.rightclaw3.addBox(-0.5F, 0F, -0.5F, 1, 2, 1);
        this.rightclaw3.setRotationPoint(-0.5F, -0.5F, -2.5F);
        setRotation(this.rightclaw3, -25F / this.radianF, 0F, 0F);
        this.righttoe3.addChild(this.rightclaw3);

        this.ironrightlegarmor = new MoCModelPart(this, 39, 97);
        this.ironrightlegarmor.addBox(-2F, -2.5F, -2F, 4, 5, 4);
        this.ironrightlegarmor.setRotationPoint(0F, 2.5F, 0F);
        this.rightlowleg.addChild(this.ironrightlegarmor);

        this.goldrightlegarmor = new MoCModelPart(this, 112, 181);
        this.goldrightlegarmor.addBox(-2F, -2.5F, -2F, 4, 5, 4);
        this.goldrightlegarmor.setRotationPoint(0F, 2.5F, 0F);
        this.rightlowleg.addChild(this.goldrightlegarmor);

        this.diamondrightlegarmor = new MoCModelPart(this, 43, 215);
        this.diamondrightlegarmor.addBox(-2F, -2.5F, -2F, 4, 5, 4);
        this.diamondrightlegarmor.setRotationPoint(0F, 2.5F, 0F);
        this.rightlowleg.addChild(this.diamondrightlegarmor);

        this.storage = new MoCModelPart(this, 28, 59);
        this.storage.addBox(-5F, -4.5F, 1.5F, 10, 5, 6);
        this.storage.setRotationPoint(0F, 0F, 0F);
        setRotation(this.storage, -0.2268928F, 0F, 0F);

        this.chestbelt = new MoCModelPart(this, 0, 201);
        this.chestbelt.addBox(-5.5F, -0.5F, -9F, 11, 11, 2);
        this.chestbelt.setRotationPoint(0F, 0F, 0F);

        this.stomachbelt = new MoCModelPart(this, 0, 201);
        this.stomachbelt.addBox(-5.5F, -0.5F, -3F, 11, 11, 2);
        this.stomachbelt.setRotationPoint(0F, 0F, 0F);

        this.ironchestarmor = new MoCModelPart(this, 0, 128);
        this.ironchestarmor.addBox(-5.5F, 2.2F, -13.5F, 11, 11, 5);
        this.ironchestarmor.setRotationPoint(0F, 0F, 0F);
        setRotation(this.ironchestarmor, -0.2602503F, 0F, 0F);

        this.ironrightshoulderpad = new MoCModelPart(this, 74, 201);
        this.ironrightshoulderpad.addBox(-6.5F, 0.5F, -13F, 5, 6, 6);
        this.ironrightshoulderpad.setRotationPoint(0F, 0F, 0F);
        setRotation(this.ironrightshoulderpad, -0.2617994F, 0F, 0F);

        this.ironleftshoulderpad = new MoCModelPart(this, 26, 201);
        this.ironleftshoulderpad.addBox(1.5F, 0.5F, -13F, 5, 6, 6);
        this.ironleftshoulderpad.setRotationPoint(0F, 0F, 0F);
        setRotation(this.ironleftshoulderpad, -0.2617994F, 0F, 0F);

        this.goldleftshoulder = new MoCModelPart(this, 71, 244);
        this.goldleftshoulder.addBox(1.5F, 0.5F, -13F, 5, 6, 6);
        this.goldleftshoulder.setRotationPoint(0F, 0F, 0F);
        setRotation(this.goldleftshoulder, -0.2617994F, 0F, 0F);

        this.goldchestarmor = new MoCModelPart(this, 71, 219);
        this.goldchestarmor.addBox(-5.5F, 2.2F, -13.5F, 11, 11, 5);
        this.goldchestarmor.setRotationPoint(0F, 0F, 0F);
        setRotation(this.goldchestarmor, -0.2602503F, 0F, 0F);

        this.goldrightshoulder = new MoCModelPart(this, 93, 244);
        this.goldrightshoulder.addBox(-6.5F, 0.5F, -13F, 5, 6, 6);
        this.goldrightshoulder.setRotationPoint(0F, 0F, 0F);
        setRotation(this.goldrightshoulder, -0.2617994F, 0F, 0F);

        this.diamondleftshoulder = new MoCModelPart(this, 0, 244);
        this.diamondleftshoulder.addBox(1.5F, 0.5F, -13F, 5, 6, 6);
        this.diamondleftshoulder.setRotationPoint(0F, 0F, 0F);
        setRotation(this.diamondleftshoulder, -0.2617994F, 0F, 0F);

        this.diamondrightshoulder = new MoCModelPart(this, 22, 244);
        this.diamondrightshoulder.addBox(-6.5F, 0.5F, -13F, 5, 6, 6);
        this.diamondrightshoulder.setRotationPoint(0F, 0F, 0F);
        setRotation(this.diamondrightshoulder, -0.2617994F, 0F, 0F);

        this.diamondchestarmor = new MoCModelPart(this, 0, 219);
        this.diamondchestarmor.addBox(-5.5F, 2.2F, -13.5F, 11, 11, 5);
        this.diamondchestarmor.setRotationPoint(0F, 0F, 0F);
        setRotation(this.diamondchestarmor, -0.2602503F, 0F, 0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        //super.render(entity, f, f1, f2, f3, f4, f5);

        MoCEntityWyvern wyvern = (MoCEntityWyvern) entity;
        int armor = wyvern.getArmorType();
        this.isRidden = (wyvern.isVehicle());
        this.isChested = wyvern.getIsChested();
        this.isSaddled = wyvern.getIsRideable();
        this.flapwings = (wyvern.wingFlapCounter != 0);
        this.onAir = wyvern.isOnAir() || wyvern.getIsFlying();
        this.diving = (wyvern.diveCounter != 0);
        this.isSitting = wyvern.getIsSitting();
        this.isGhost = wyvern.getIsGhost();
        this.openMouth = wyvern.mouthCounter;

        setRotationAngles(f, f1, f2, f3, f4, f5);//, onAir, flapwings, isRidden, openMouth, diving, isSitting);
        float yOffset = wyvern.getAdjustedYOffset();
        glPushMatrix();
        glTranslatef(0F, yOffset, 0F);

        if (isGhost) {
            float transparency = wyvern.tFloat();
            glColor4f(0.8F, 0.8F, 0.8F, transparency);
            //glScalef(1.3F, 1.0F, 1.3F);
        }
        this.back1.render(f5);
        this.Tail.render(f5);

        this.chest.render(f5);

        this.LeftWing.render(f5);
        this.RightWing.render(f5);

        this.rightshoulder.render(f5);
        this.leftshoulder.render(f5);

        this.neckplate3.render(f5);
        this.neck3.render(f5);
        this.torso.render(f5);

        if (isChested) {
            this.storage.render(f5);
        }

        if (isSaddled) {
            this.saddle.render(f5);
            this.mouthrod.isHidden = false; //render(f5);
            this.helmetstrap1.isHidden = false; //render(f5);
            this.helmetstrap2.isHidden = false; //render(f5);
            this.chestbelt.render(f5);
            this.stomachbelt.render(f5);

            if (isRidden) {
                this.controlrope1.isHidden = false;
                this.controlrope2.isHidden = false;
            } else {
                this.controlrope1.isHidden = true;
                this.controlrope2.isHidden = true;
            }
        } else {
            this.mouthrod.isHidden = true;
            this.helmetstrap1.isHidden = true;
            this.helmetstrap2.isHidden = true;
        }

        this.ironhelmethorn1.isHidden = true;
        this.ironhelmethorn2.isHidden = true;
        this.ironhelmet.isHidden = true;
        this.ironhelmetsnout.isHidden = true;
        this.ironrightlegarmor.isHidden = true;
        this.ironleftlegarmor.isHidden = true;
        this.ironchestarmor.isHidden = true;
        this.ironrightshoulderpad.isHidden = true;
        this.ironleftshoulderpad.isHidden = true;

        this.goldleftshoulder.isHidden = true;
        this.goldchestarmor.isHidden = true;
        this.goldrightshoulder.isHidden = true;
        this.goldleftlegarmor.isHidden = true;
        this.goldrightlegarmor.isHidden = true;
        this.goldhelmethorn1.isHidden = true;
        this.goldhelmethorn2.isHidden = true;
        this.goldhelmet.isHidden = true;
        this.goldhelmetsnout.isHidden = true;

        this.diamondleftshoulder.isHidden = true;
        this.diamondrightshoulder.isHidden = true;
        this.diamondchestarmor.isHidden = true;
        this.diamondleftlegarmor.isHidden = true;
        this.diamondrightlegarmor.isHidden = true;
        this.diamondhelmet.isHidden = true;
        this.diamondhelmethorn2.isHidden = true;
        this.diamondhelmethorn1.isHidden = true;
        this.diamondhelmetsnout.isHidden = true;

        switch (armor) {
            case 1:
                this.ironhelmethorn1.isHidden = false;
                this.ironhelmethorn2.isHidden = false;
                this.ironhelmet.isHidden = false;
                this.ironhelmetsnout.isHidden = false;
                this.ironrightlegarmor.isHidden = false;
                this.ironleftlegarmor.isHidden = false;
                this.ironchestarmor.isHidden = false;
                this.ironrightshoulderpad.isHidden = false;
                this.ironleftshoulderpad.isHidden = false;
                break;
            case 2:
                this.goldleftshoulder.isHidden = false;
                this.goldchestarmor.isHidden = false;
                this.goldrightshoulder.isHidden = false;
                this.goldleftlegarmor.isHidden = false;
                this.goldrightlegarmor.isHidden = false;
                this.goldhelmethorn1.isHidden = false;
                this.goldhelmethorn2.isHidden = false;
                this.goldhelmet.isHidden = false;
                this.goldhelmetsnout.isHidden = false;
                break;
            case 3:
                this.diamondleftshoulder.isHidden = false;
                this.diamondrightshoulder.isHidden = false;
                this.diamondchestarmor.isHidden = false;
                this.diamondleftlegarmor.isHidden = false;
                this.diamondrightlegarmor.isHidden = false;
                this.diamondhelmet.isHidden = false;
                this.diamondhelmethorn2.isHidden = false;
                this.diamondhelmethorn1.isHidden = false;
                this.diamondhelmetsnout.isHidden = false;
                break;

        }

        this.MainHead.render(f5);
        this.leftupleg.render(f5);
        this.rightupleg.render(f5);

        this.ironchestarmor.render(f5);
        this.ironrightshoulderpad.render(f5);
        this.ironleftshoulderpad.render(f5);
        this.goldleftshoulder.render(f5);
        this.goldchestarmor.render(f5);
        this.goldrightshoulder.render(f5);
        this.diamondleftshoulder.render(f5);
        this.diamondrightshoulder.render(f5);
        this.diamondchestarmor.render(f5);
        if (isGhost) {
            glResetColor();
        }
        glPopMatrix();
    }

    private void setRotation(MoCModelPart model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    @SuppressWarnings("unused")
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {//, boolean onAir, boolean flapwings, boolean rider, int openMouth, boolean diving, boolean sitting) {
        float RLegXRot = Mth.cos((f * 0.6662F) + 3.141593F) * 0.8F * f1;
        float LLegXRot = Mth.cos(f * 0.6662F) * 0.8F * f1;

        f3 = MoCTools.realAngle(f3);

        float f10 = 60F;
        if (f3 > f10) {
            f3 = f10;
        }
        if (f3 < -f10) {
            f3 = -f10;
        }
        this.neck2.rotateAngleX = -66F / this.radianF + (f4 * 1 / 3F / this.radianF);
        this.neck1.rotateAngleX = 30F / this.radianF + (f4 * 2 / 3F / this.radianF);

        this.head.rotateAngleX = 45F / this.radianF;

        this.neck2.rotateAngleY = (f3 * 2 / 3F) / this.radianF;
        this.neck1.rotateAngleY = (f3 * 1 / 3F) / this.radianF;

        this.head.rotateAngleY = 0F;
        this.head.rotateAngleZ = 0F;

        if (isRidden) {
            //straight neck when mounted
            this.neck1.rotateAngleY = 0F;
            this.neck2.rotateAngleY = 0F;

            if (onAir) {
                this.neck1.rotateAngleX = 0F;
                this.neck2.rotateAngleX = 0F;

            } else {

                this.neck2.rotateAngleX = -66F / this.radianF + (RLegXRot * 1 / 60F);
                this.neck1.rotateAngleX = 30F / this.radianF + (RLegXRot * 2 / 60F);
            }
        }
        float TailXRot = Mth.cos(f * 0.4F) * 0.2F * f1;
        this.tail1.rotateAngleX = (-19F / this.radianF);// - TailXRot;
        this.tail2.rotateAngleX = (-16F / this.radianF);// + TailXRot;
        this.tail3.rotateAngleX = (7F / this.radianF);// + TailXRot;
        this.tail4.rotateAngleX = (11F / this.radianF);// + TailXRot;
        this.tail5.rotateAngleX = (8F / this.radianF);

        float t = f / 2;

        /*
         * if (movetail) { t = f2/4F; }
         */
        float A = 0.15F;//0.8F;
        float w = 0.9F;
        float k = 0.6F;

        int i = 0;
        float tailLat = 0F;
        tailLat = A * Mth.sin(w * t - k * i++);
        this.tail1.rotateAngleY = tailLat;
        tailLat = A * Mth.sin(w * t - k * i++);
        this.tail2.rotateAngleY = tailLat;
        tailLat = A * Mth.sin(w * t - k * i++);
        this.tail3.rotateAngleY = tailLat;
        tailLat = A * Mth.sin(w * t - k * i++);
        this.tail4.rotateAngleY = tailLat;
        tailLat = A * Mth.sin(w * t - k * i++);
        this.tail5.rotateAngleY = tailLat;

        float WingSpread = Mth.cos(f * 0.3F) * 0.9F * f1;

        /**
         * flapping wings or cruising. IF flapping wings, move up and down. if
         * cruising, movement depends of speed
         */
        //float WingRot = 0F;
        if (flapwings && !isGhost) {
            WingSpread = Mth.cos((f2 * 0.3F) + 3.141593F) * 1.2F;// * f1;
        } else
        //cruising
        {
            //WingRot = Mth.cos((f * 0.6662F) + 3.141593F) * 1.2F * f1;
            WingSpread = Mth.cos((f * 0.5F)) * 0.1F;//* 1.2F * f1;
        }

        if (onAir || isGhost) {
            //rightfing1a.rotateAngleY = -70F/radianF+ WingSpread;

            float speedMov = (f1 * 0.5F);
            if (isGhost) {
                speedMov = 0.5F;
            }

            this.leftuparm.rotateAngleZ = WingSpread * 2 / 3F;
            this.rightuparm.rotateAngleZ = -WingSpread * 2 / 3F;
            this.leftlowarm.rotateAngleZ = WingSpread * 0.1F;
            this.leftfing1a.rotateAngleZ = WingSpread * 1F;
            this.leftfing2a.rotateAngleZ = WingSpread * 0.8F;

            this.rightlowarm.rotateAngleZ = -WingSpread * 0.1F;
            this.rightfing1a.rotateAngleZ = -WingSpread * 1F;
            this.rightfing2a.rotateAngleZ = -WingSpread * 0.8F;

            //System.out.println("WingSpread = " + WingSpread);
            this.leftuparm.rotateAngleY = -10F / this.radianF - (WingSpread / 2.5F);
            this.leftlowarm.rotateAngleY = 15F / this.radianF + (WingSpread / 2.5F);
            this.leftfing1a.rotateAngleY = 70F / this.radianF;
            this.leftfing2a.rotateAngleY = 35F / this.radianF;
            this.leftfing3a.rotateAngleY = -5F / this.radianF;
            this.rightuparm.rotateAngleY = 10F / this.radianF + (WingSpread / 2.5F);
            this.rightlowarm.rotateAngleY = -15F / this.radianF - (WingSpread / 2.5F);
            this.rightfing1a.rotateAngleY = -70F / this.radianF;
            this.rightfing2a.rotateAngleY = -35F / this.radianF;
            this.rightfing3a.rotateAngleY = 5F / this.radianF;

            this.leftupleg.rotateAngleX = speedMov;
            this.leftmidleg.rotateAngleX = speedMov;
            this.leftfoot.rotateAngleX = 25F / this.radianF;
            this.lefttoe1.rotateAngleX = speedMov;
            this.lefttoe2.rotateAngleX = speedMov;
            this.lefttoe3.rotateAngleX = speedMov;
            this.rightfoot.rotateAngleX = 25F / this.radianF;
            this.rightupleg.rotateAngleX = speedMov;
            this.rightmidleg.rotateAngleX = speedMov;
            this.righttoe1.rotateAngleX = speedMov;
            this.righttoe2.rotateAngleX = speedMov;
            this.righttoe3.rotateAngleX = speedMov;

        } else {

            this.leftlowarm.rotateAngleZ = 0F;
            this.leftfing1a.rotateAngleZ = 0F;
            this.leftfing2a.rotateAngleZ = 0F;
            this.rightlowarm.rotateAngleZ = 0F;
            this.rightfing1a.rotateAngleZ = 0F;
            this.rightfing2a.rotateAngleZ = 0F;
            //leftuparm.rotateAngleX = RLegXRot;
            //rightuparm.rotateAngleX = LLegXRot;

            this.leftuparm.rotateAngleZ = 30F / this.radianF;
            this.leftuparm.rotateAngleY = -60F / this.radianF + (LLegXRot / 5F);

            this.leftlowarm.rotateAngleY = 105F / this.radianF;
            this.leftfing1a.rotateAngleY = -20F / this.radianF;
            this.leftfing2a.rotateAngleY = -26F / this.radianF;
            this.leftfing3a.rotateAngleY = -32F / this.radianF;

            this.rightuparm.rotateAngleY = 60F / this.radianF - (RLegXRot / 5F);
            this.rightuparm.rotateAngleZ = -30F / this.radianF;

            this.rightlowarm.rotateAngleY = -105F / this.radianF;
            this.rightfing1a.rotateAngleY = 16F / this.radianF;
            this.rightfing2a.rotateAngleY = 26F / this.radianF;
            this.rightfing3a.rotateAngleY = 32F / this.radianF;

            //test mouth opening

            this.leftupleg.rotateAngleX = -25F / this.radianF + LLegXRot;
            this.rightupleg.rotateAngleX = -25F / this.radianF + RLegXRot;

            this.leftmidleg.rotateAngleX = 0F;
            this.leftlowleg.rotateAngleX = 0F;
            this.leftfoot.rotateAngleX = 25F / this.radianF - (LLegXRot);
            this.lefttoe1.rotateAngleX = LLegXRot;
            this.lefttoe2.rotateAngleX = LLegXRot;
            this.lefttoe3.rotateAngleX = LLegXRot;

            this.rightmidleg.rotateAngleX = 0F;
            this.rightlowleg.rotateAngleX = 0F;
            this.rightfoot.rotateAngleX = 25F / this.radianF - (RLegXRot);
            this.righttoe1.rotateAngleX = RLegXRot;
            this.righttoe2.rotateAngleX = RLegXRot;
            this.righttoe3.rotateAngleX = RLegXRot;

        }

        if (isSitting) {
            this.leftupleg.rotateAngleX = 45F / this.radianF + LLegXRot;
            this.rightupleg.rotateAngleX = 45F / this.radianF + RLegXRot;
            this.leftmidleg.rotateAngleX = 30F;
            this.rightmidleg.rotateAngleX = 30F;
            this.neck2.rotateAngleX = -36F / this.radianF + (f4 * 1 / 3F / this.radianF);
            this.neck1.rotateAngleX = 30F / this.radianF + (f4 * 2 / 3F / this.radianF);
        }
        if (diving) {
            this.leftuparm.rotateAngleZ = -40F / this.radianF;
            this.rightuparm.rotateAngleZ = 40F / this.radianF;
            this.leftlowarm.rotateAngleZ = 0F;
            this.leftfing1a.rotateAngleZ = 0F;
            this.leftfing2a.rotateAngleZ = 0F;

            this.rightlowarm.rotateAngleZ = 0F;
            this.rightfing1a.rotateAngleZ = 0F;
            this.rightfing2a.rotateAngleZ = 0F;

            //leftuparm.rotateAngleZ = 30F/radianF ;
            this.leftuparm.rotateAngleY = -50F / this.radianF;// + (LLegXRot /5F);
            this.leftlowarm.rotateAngleY = 30F / this.radianF;
            this.leftfing1a.rotateAngleY = 50F / this.radianF;
            this.leftfing2a.rotateAngleY = 30F / this.radianF;
            this.leftfing3a.rotateAngleY = 10F / this.radianF;

            this.rightuparm.rotateAngleY = 50F / this.radianF;// - (RLegXRot /5F);
            //rightuparm.rotateAngleZ = -30F/radianF;

            this.rightlowarm.rotateAngleY = -30F / this.radianF;
            this.rightfing1a.rotateAngleY = -50F / this.radianF;
            this.rightfing2a.rotateAngleY = -30F / this.radianF;
            this.rightfing3a.rotateAngleY = -10F / this.radianF;
        }

        if (openMouth != 0) {
            float mouthMov = (Mth.cos((openMouth - 15) * 0.11F) * 0.8F);
            this.Jaw.rotateAngleX = (-10F / this.radianF) + mouthMov;
            this.leftearskin.rotateAngleY = +mouthMov;
            this.rightearskin.rotateAngleY = -mouthMov;

        } else {
            this.Jaw.rotateAngleX = -10F / this.radianF;
            this.leftearskin.rotateAngleY = 0F;
            this.rightearskin.rotateAngleY = 0F;
        }

    }

}
