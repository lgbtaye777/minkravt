package com.AdamNew.dynamicwaters.river;

public record RiverInfo(River.Edge edge, Flow flow, double distSq, double widthSq) {
   public double normDistSq() {
      return this.distSq / this.widthSq;
   }
}
