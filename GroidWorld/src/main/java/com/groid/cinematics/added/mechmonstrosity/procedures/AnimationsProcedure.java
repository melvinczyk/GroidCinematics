package com.groid.cinematics.added.mechmonstrosity.procedures;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class AnimationsProcedure {
   public static String execute(Entity entity) {
      if (entity == null) {
         return "";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 1.0 && ((MechMonstrosityEntity)entity).animationprocedure.equals("A04")) {
         return "A041";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 7.0 && ((MechMonstrosityEntity)entity).animationprocedure.equals("A06")) {
         return "A061";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 2.0 && ((MechMonstrosityEntity)entity).animationprocedure.equals("A04")) {
         return "idle";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 6.0 && ((MechMonstrosityEntity)entity).animationprocedure.equals("A06")) {
         return "idle";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 1.0) {
         return "A01";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 2.0) {
         return "A02";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 3.0) {
         return "A03";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 4.0) {
         return "A04";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 5.0) {
         return "A05";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 6.0) {
         return "A06";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 7.0) {
         return "A07";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 8.0) {
         return "A08";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 9.0) {
         return "A09";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 10.0) {
         return "A10";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 12.0) {
         return "A12";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 13.0) {
         return "A13";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 14.0) {
         return "A14";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 15.0) {
         return "walk";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 16.0) {
         return "A16";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 17.0) {
         return "A17";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 18.0) {
         return "A18";
      } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 19.0) {
         return "A19";
      } else {
         return ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).getBaseValue() == 20.0 ? "A20" : "empty";
      }
   }
}
