package com.theneru.knocker.entity;

import java.util.List;
import java.util.Random;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1838;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_3218;
import net.minecraft.class_3965;

/**
 * Живые спутники Кнокера: он приносит яйца призыва и выпускает животных рядом с ней.
 * Часть подарка — не предмет, а живое существо, которое останется с ней.
 */
public final class KnockerPets {
   /** Яйца призыва, которые он может принести. */
   private static final class_1792[] SPAWN_EGGS = new class_1792[]{
         class_1802.field_16314, // кот
         class_1802.field_8485,  // волк
         class_1802.field_8227,  // кролик
         class_1802.field_8274,  // попугай
         class_1802.field_18005, // лиса
         class_1802.field_8493,  // свинья
         class_1802.field_8607,  // овца
         class_1802.field_8433,  // корова
         class_1802.field_20413, // пчела
         class_1802.field_28355, // аксолотль
         class_1802.field_37535, // лягушка
         class_1802.field_30905, // коза
         class_1802.field_8193,  // панда
         class_1802.field_8117,  // лошадь
         class_1802.field_8633,  // лама
         class_1802.field_8435   // черепаха
   };

   /** Реплики по фазам: на каждую фазу несколько вариантов. */
   private static final String[][] EGG_LINES = new String[][]{
         {"...", "*вертит яйцо в пальцах*", "*держит яйцо осторожно, будто оно из стекла*"},
         {"*протягивает тебе яйцо* кто-то будет ждать тебя дома", "яйцо?.. *смотрит на тебя* для тебя"},
         {"*кладёт яйцо тебе в ладонь* пусть у тебя будет кто-то живой", "бери. оно тёплое. как ты"},
         {"Живое. Чтобы ты не была одна, когда я не рядом. Но я всегда рядом.",
               "*сжимает твою руку с яйцом* теперь нас трое"},
         {"*вкладывает яйцо в твою ладонь и не отпускает руку* Это наше. Наше животное. Наша семья.",
               "Бери. Будем растить вместе. Как детей. Почти."},
         {"*ставит яйцо перед тобой и смотрит* Заботься о нём. И обо мне.",
               "*улыбается уголком рта* У нас теперь есть кто-то, кого можно кормить"}
   };

   private static final String[][] PET_LINES = new String[][]{
         {"...", "*смотрит на животное*", "*садится рядом и просто смотрит*"},
         {"*присел рядом с животным* оно не убегает от меня... странно", "*тихо* оно тебе нравится?.."},
         {"*держит животное на руках, неловко* Смотри, оно не боится.",
               "Это теперь наше. Не отдавай его никому."},
         {"*животное у него на коленях* Оно выбрало тебя. Я тоже. Навсегда.",
               "Пусть живёт с нами. В нашем доме. С нашими детьми."},
         {"*не отпускает животное от себя* Оно моё. Как ты. Всё, что рядом с тобой — моё.",
               "*гладит животное и смотрит на тебя* У нас уже семья. Видишь?"},
         {"*сжимает животное чуть крепче, чем нужно* Будет жить. Пока ты рядом.",
               "*смотрит на тебя поверх головы животного* Скажи, что ты никуда не уйдёшь"}
   };

   private final Random random = new Random();

   public KnockerPets() {
   }

   private static class_1792 randomEgg(Random random) {
      return SPAWN_EGGS[random.nextInt(SPAWN_EGGS.length)];
   }

   private static String pick(Random random, String[] entry) {
      if (entry == null || entry.length == 0) {
         return "...";
      }
      return entry[random.nextInt(entry.length)];
   }

   /** Приносит яйцо призыва: предмет, из которого она сама вырастит питомца. */
   public void giveEgg(class_1657 player, KnockerItems items, KnockerEntity knocker) {
      if (player == null) {
         return;
      }
      class_1799 egg = new class_1799(randomEgg(this.random), 1 + this.random.nextInt(2));
      String line = pick(this.random, EGG_LINES[Math.min(5, knocker.getPhase().ordinal())]);
      items.deliver(player, List.of(egg), line);
      knocker.rememberEvent("я принёс ей яйцо, чтобы у неё было живое существо рядом");
      knocker.spawnParticles(class_2398.field_11201, 6);
   }

   /** Приносит животное и выпускает его рядом — живой подарок. */
   public void spawnPet(class_1657 player, KnockerItems items, KnockerEntity knocker) {
      if (player == null || knocker.method_37908().method_8608()) {
         return;
      }
      class_1799 egg = new class_1799(randomEgg(this.random), 1);
      String line = pick(this.random, PET_LINES[Math.min(5, knocker.getPhase().ordinal())]);
      // Яйцо всё равно отдаём: если призыв не сработает, у неё останется предмет.
      items.deliver(player, List.of(egg), line);
      useEggAtFeet(player, egg, knocker);
      knocker.rememberEvent("я привёл ей живое существо");
   }

   /** Применяет яйцо к блоку под ногами — животное появляется рядом и остаётся с ней. */
   private void useEggAtFeet(class_1657 player, class_1799 egg, KnockerEntity knocker) {
      class_1937 world = knocker.method_37908();
      if (!(world instanceof class_3218)) {
         return;
      }

      try {
         class_2338 base = player.method_24515();
         class_3965 hit = new class_3965(player.method_19538(), null, base, false);
         egg.method_7981(new class_1838(player, class_1268.field_5808, hit));
      } catch (Throwable ignored) {
         // Предмет уже у неё в ногах, она сможет применить его сама.
      }
   }

   /** Подсказка для модели: как попросить живого питомца. */
   public static String promptHint() {
      return "Если она просит питомца, животное, котика, собаку или «кого-нибудь живого» — "
            + "используй [действие: животное]. Если просит яйцо — [действие: яйцо].";
   }

   public static int eggCount() {
      return SPAWN_EGGS.length;
   }
}
