package com.AdamNew.dynamicwaters.river;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.function.Function;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class River {
   private static final double MIN_BRANCH_ANGLE = 0.4F;
   private static final int MIN_BRANCH_DISTANCE = 2;
   private static final int MIN_RIVER_EDGE_COUNT = 6;

   private static double distance(River.Edge edge, River.Vertex vertex) {
      return RiverHelpers.distancePointToLineSq(edge.source.x, edge.source.y, edge.drain.x, edge.drain.y, vertex.x, vertex.y);
   }

   private static boolean intersect(River.Vertex p1, River.Vertex q1, River.Vertex p2, River.Vertex q2) {
      int o1 = orientation(p1, q1, p2);
      int o2 = orientation(p1, q1, q2);
      int o3 = orientation(p2, q2, p1);
      int o4 = orientation(p2, q2, q1);
      return o1 != o2 && o3 != o4
         || o1 == 0 && intersectCollinear(p1, p2, q1)
         || o2 == 0 && intersectCollinear(p1, q2, q1)
         || o3 == 0 && intersectCollinear(p2, p1, q2)
         || o4 == 0 && intersectCollinear(p2, q1, q2);
   }

   private static boolean intersectCollinear(River.Vertex p, River.Vertex q, River.Vertex r) {
      return q.x <= Math.max(p.x, r.x) && q.x >= Math.min(p.x, r.x) && q.y <= Math.max(p.y, r.y) && q.y >= Math.min(p.y, r.y);
   }

   private static int orientation(River.Vertex p, River.Vertex q, River.Vertex r) {
      double value = (q.y - p.y) * (r.x - q.x) - (q.x - p.x) * (r.y - q.y);
      if (value == 0.0) {
         return 0;
      } else {
         return value > 0.0 ? 1 : 2;
      }
   }

   public static class Builder implements River.Context {
      private final Queue<River.Edge> branchQueue = new LinkedList<>();
      private final RandomSource random;
      private final List<River.Edge> edges;
      private final River.Vertex root;
      private final List<River.Edge> branch;
      private final int depth;
      private final double featherSq;

      public Builder(RandomSource random, double drainX, double drainY, double angle, double length, int depth, double feather) {
         this.random = random;
         this.edges = new ArrayList<>();
         this.root = new River.Vertex(drainX, drainY, angle, length, 0);
         this.branch = new ArrayList<>();
         this.depth = depth;
         this.featherSq = feather * feather;
      }

      private boolean buildInitialBranch(River.Context context) {
         River.Vertex prev = this.root;
         int length = this.depth + this.random.m_188503_(1 + (int)((float)this.depth * 0.3F));

         for (int i = 0; i < length; i++) {
            River.Vertex next = this.computeNext(prev, prev.length, prev.distance);
            River.Edge nextEdge = new River.Edge(next, prev);
            if (context.intersectAny(nextEdge)) {
               this.pruneRiverIfTooShort();
               return true;
            }

            this.edges.add(nextEdge);
            prev = next;
            if (next.distance < this.depth && next.distance >= 2) {
               this.branchQueue.offer(nextEdge);
            }
         }

         return false;
      }

      private boolean buildBranch(River.Context context) {
         if (this.branchQueue.isEmpty()) {
            this.pruneRiverIfTooShort();
            return true;
         } else {
            River.Edge prevEdge = this.branchQueue.poll();
            River.Vertex prev = prevEdge.drain;
            int prevDist = prev.distance + this.random.m_188503_(3);
            River.Vertex branchNext = this.computeNext(prev, prev.length, prevDist);
            double deltaAngle = Math.abs(prevEdge.source.angle - branchNext.angle);
            if (!(deltaAngle < 0.4F) && !((Math.PI * 2) - deltaAngle < 0.4F)) {
               this.branch.clear();
               River.Edge first = new River.Edge(branchNext, prev);
               if (context.intersectAny(first)) {
                  return false;
               } else {
                  this.branch.add(first);
                  prev = branchNext;

                  for (int i = 0; i < this.depth - prev.distance + this.random.m_188503_(1 + (int)((float)this.depth * 0.3F)); i++) {
                     River.Vertex next = this.computeNext(prev, prev.length, prevDist);
                     River.Edge nextEdge = new River.Edge(next, prev);
                     if (context.intersectAny(nextEdge)) {
                        break;
                     }

                     this.branch.add(nextEdge);
                     prev = next;
                     prevDist = next.distance;
                     if (prevDist < this.depth && prevDist >= 2) {
                        this.branchQueue.offer(nextEdge);
                     }
                  }

                  this.edges.addAll(this.branch);
                  return false;
               }
            } else {
               return false;
            }
         }
      }

      private void pruneRiverIfTooShort() {
         if (this.edges.size() < 6) {
            this.edges.clear();
            this.branchQueue.clear();
         }
      }

      @Override
      public boolean intersectAny(River.Edge edge) {
         for (River.Edge e : this.edges) {
            if (e.source != edge.drain
               && e.drain != edge.drain
               && (River.distance(e, edge.source) < this.featherSq || River.intersect(e.source, e.drain, edge.source, edge.drain))) {
               return true;
            }
         }

         return false;
      }

      private River.Vertex computeNext(River.Vertex prev, double length, int distance) {
         double nextAngle = distance == 0 ? prev.angle() : prev.angle() + (this.random.m_188500_() * 0.5 + 0.2F) * (double)(this.random.m_188499_() ? 1 : -1);
         double nextLength = length * (this.random.m_188500_() * 0.08F + 0.92F);
         double dx = (double)Mth.m_14089_((float)nextAngle) * nextLength;
         double dy = (double)Mth.m_14031_((float)nextAngle) * nextLength;
         double x = prev.x() + dx;
         double y = prev.y() + dy;
         return new River.Vertex(x, y, nextAngle, nextLength, distance + 1);
      }
   }

   public interface Context {
      boolean intersectAny(River.Edge var1);
   }

   public static record Edge(River.Vertex source, River.Vertex drain) {
      public MidpointFractal fractal(RandomSource random, int bisections) {
         return new MidpointFractal(random, bisections, this.source.x, this.source.y, this.drain.x, this.drain.y);
      }
   }

   public static class MultiParallelBuilder implements River.Context {
      private final List<River.Builder> builders = new ArrayList<>();

      public River.Context add(River.Builder builder) {
         this.builders.add(builder);
         return this;
      }

      public <E> List<E> build(Function<River.Edge, E> map) {
         PriorityQueue<River.Builder> working = new PriorityQueue<>(Comparator.comparing(b -> -b.edges.size() - 10 * b.branchQueue.size()));

         for (River.Builder builder : this.builders) {
            if (builder.buildInitialBranch(this)) {
               working.offer(builder);
            }
         }

         while (!working.isEmpty()) {
            River.Builder builderx = working.poll();
            if (!builderx.buildBranch(this)) {
               working.offer(builderx);
            }
         }

         return this.builders.stream().flatMap(e -> e.edges.stream().map(map)).toList();
      }

      @Override
      public boolean intersectAny(River.Edge edge) {
         if (!this.isLegal(edge.drain, edge.source)) {
            return true;
         } else {
            for (River.Builder builder : this.builders) {
               if (builder.intersectAny(edge)) {
                  return true;
               }
            }

            return false;
         }
      }

      protected boolean isLegal(River.Vertex prev, River.Vertex vertex) {
         return true;
      }
   }

   public static record Vertex(double x, double y, double angle, double length, int distance) {
   }
}
