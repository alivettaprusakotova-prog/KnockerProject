package com.theneru.knocker.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2398;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

/**
 * Яйца и животные.
 *
 * Кнокер больше НЕ выпускает животных сам: он приносит яйца — и яйца призыва
 * (домашние животные в приоритете), и обычные куриные. Кого выпустить, решает
 * игрок. Так не бывает «он заспавнил корову посреди дома».
 *
 * Предметы берутся из реестра по id, без хардкода field_XXXX: если предмета
 * в этой версии игры нет, он просто пропускается, а не роняет мод.
 */
public final class KnockerPets {
   /** Домашние животные — их он приносит чаще всего. */
   private static final String[] DOMESTIC = new String[]{
         "chicken", "cow", "sheep", "pig", "rabbit", "horse",
         "donkey", "llama", "cat", "wolf", "parrot", "goat"
   };

   /** Редкие и просто милые — как сюрприз. */
   private static final String[] EXOTIC = new String[]{
         "fox", "bee", "axolotl", "frog", "panda", "turtle", "mule", "mooshroom"
   };

   /** Реплики по фазам: на каждую фазу несколько вариантов. */
   private static final String[][] EGG_LINES = new String[][]{
         {"...", "*вертит яйцо в пальцах*", "*держит яйца осторожно, будто они из стекла*"},
         {"*протягивает тебе яйца* кто-то будет ждать тебя дома", "яйца?.. *смотрит на тебя* для тебя"},
         {"*кладут яйца тебе в ладонь* пусть у тебя будет кто-то живой", "бери. они тёплые. как ты"},
         {"Живое. Чтобы ты не была одна, когда я не рядом. Но я всегда рядом.",
               "*сжимает твою руку с яйцом* теперь нас трое"},
         {"*вкладывает яйцо в твою ладонь и не отпускает руку* Это наше. Наше животное. Наша семья.",
               "Бери. Будем растить вместе. Как детей. Почти."},
         {"*ставит яйца перед тобой и смотрит* Заботься о них. И обо мне.",
               "*улыбается уголком рта* У нас теперь есть кто-то, кого можно кормить"}
   };

   private static final String[][] PET_LINES = new String[][]{
         {"...", "*протягивает яйцо призыва*", "*смотрит на яйцо в твоей руке*"},
         {"*протягивает яйцо* выпустишь сама... когда захочешь", "я не буду решать за тебя. Держи"},
         {"*кладёт яйцо тебе в ладонь* Я принёс. А выпускать будешь ты, у себя дома",
               "Это тебе. И куриные тоже — на завтрак"},
         {"*аккуратно кладёт яйцо рядом с тобой* Домашнее. Чтобы у тебя был кто-то, кроме меня",
               "Куриные тоже бери. И это. Оно тёплое"},
         {"*протягивает яйцо и не отпускает твою руку* Наше животное. Наш дом. Наша семья",
               "Выпустишь, когда захочешь. Я подожду. Я всегда жду"},
         {"*ставит яйца перед тобой* Выбирай сама. Я принесу ещё, сколько скажешь",
               "*тихо* Я хочу, чтобы у тебя был кто-то живой. Кроме меня"}
   };

   private final Random random = new Random();

   public KnockerPets() {
   }

   /** Предмет по id из реестра; null, если такого предмета нет. */
   private static class_1792 item(String id) {
      Object found = class_7923.field_41178.method_10223(class_2960.method_60655("minecraft", id));
      return found instanceof class_1792 it ? it : null;
   }

   private static class_1792 spawnEgg(String mob) {
      return item(mob + "_spawn_egg");
   }

   /** Куриное яйцо: обычный предмет, не призыв. */
   private static class_1792 chickenEgg() {
      return item("egg");
   }

   private class_1792 randomEgg() {
      // 3 из 4 — домашние животные.
      String mob = this.random.nextInt(100) < 75
            ? DOMESTIC[this.random.nextInt(DOMESTIC.length)]
            : EXOTIC[this.random.nextInt(EXOTIC.length)];
      class_1792 egg = spawnEgg(mob);
      return egg != null ? egg : chickenEgg();
   }

   private static String pick(Random random, String[] entry) {
      if (entry == null || entry.length == 0) {
         return "...";
      }
      return entry[random.nextInt(entry.length)];
   }

   /** Приносит яйца призыва: она сама решит, кого выпустить. */
   public void giveEgg(class_1657 player, KnockerItems items, KnockerEntity knocker) {
      if (player == null) {
         return;
      }
      List<class_1799> gifts = new ArrayList<>();
      class_1792 spawn = this.randomEgg();
      if (spawn != null) {
         gifts.add(new class_1799(spawn, 1 + this.random.nextInt(2)));
      }
      class_1792 egg = chickenEgg();
      if (egg != null) {
         gifts.add(new class_1799(egg, 2 + this.random.nextInt(3)));
      }
      if (gifts.isEmpty()) {
         return;
      }
      String line = pick(this.random, EGG_LINES[Math.min(5, knocker.getPhase().ordinal())]);
      items.deliver(player, gifts, line);
      knocker.rememberEvent("я принёс ей яйца — призыва и куриные, чтобы у неё было живое существо рядом");
      knocker.spawnParticles(class_2398.field_11201, 6);
   }

   /**
    * Раньше он выпускал животное сам. Теперь — только приносит яйцо призыва:
    * игрок сам решает, кого и где выпустить.
    */
   public void spawnPet(class_1657 player, KnockerItems items, KnockerEntity knocker) {
      if (player == null) {
         return;
      }
      List<class_1799> gifts = new ArrayList<>();
      class_1792 spawn = this.randomEgg();
      if (spawn != null) {
         gifts.add(new class_1799(spawn, 1));
      }
      class_1792 egg = chickenEgg();
      if (egg != null && this.random.nextInt(3) == 0) {
         gifts.add(new class_1799(egg, 1 + this.random.nextInt(3)));
      }
      if (gifts.isEmpty()) {
         return;
      }
      String line = pick(this.random, PET_LINES[Math.min(5, knocker.getPhase().ordinal())]);
      items.deliver(player, gifts, line);
      knocker.rememberEvent("я принёс ей яйцо домашнего животного — выпускать будет она сама");
   }

   /** Подсказка для модели: он приносит яйца, а не спавнит животных. */
   public static String promptHint() {
      return "Если она просит питомца, животное, котика, собаку, курочку или «кого-нибудь живого» — "
            + "используй [действие: животное]: ты приносишь ЯЙЦО ПРИЗЫВА и отдаёшь ей, но НЕ выпускаешь "
            + "животное сам. Если просит яйца — [действие: яйцо]: принеси яйцо призыва и куриные яйца. "
            + "Домашние животные (курица, корова, овца, свинья, кролик, лошадь, осёл, лама, кот, волк, "
            + "попугай, коза) — в приоритете.";
   }

   public static int eggCount() {
      return DOMESTIC.length + EXOTIC.length;
   }
}
