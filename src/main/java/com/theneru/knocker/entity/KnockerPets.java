package com.theneru.knocker.entity;

import com.theneru.knocker.util.KnockerPhase;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_3218;

/**
 * Живые спутники Кнокера: он приносит яйца призыва и выпускает животных рядом с ней.
 * Часть подарка — не предмет, а живое существо, которое останется рядом.
 */
public final class KnockerPets {
   /** Яйца призыва, которые он может принести. */
   private static final class_1792[] SPAWN_EGGS = new class_1792[]{
         class_1802.field_16314, // cat
         class_1802.field_8485,  // wolf
         class_1802.field_8227,  // rabbit
         class_1802.field_8274,  // parrot
         class_1802.field_18005, // fox
         class_1802.field_8493,  // pig
         class_1802.field_8607,  // sheep
         class_1802.field_8433,  // cow
         class_1802.field_20413, // bee
         class_1802.field_28355, // axolotl
         class_1802.field_37535, // frog
         class_1802.field_30905, // goat
         class_1802.field_8193,  // panda
         class_1802.field_8117,  // horse
         class_1802.field_8633,  // llama
         class_1802.field_8435   // turtle
   };

   private static final String[][] EGG_LINES = new String[][]{
         {"...|*вертит яйцо в пальцах*", "*держит яйцо так осторожно, будто оно из стекла*"},
         {"*протягивает тебе яйцо* кто-то будет ждать тебя дома", "яйцо?.. *смотрит на тебя* для тебя"},
         {"*кладёт яйцо тебе в ладонь* пусть у тебя будет кто-то живой... кроме меня",
               "бери. оно тёплое. как ты"},
         {"Живое. Чтобы ты не была одна, когда я не рядом. Но я всегда рядом.",
               "*сжимает твою руку с яйцом* теперь нас трое"},
         {"*вкладывает яйцо в твою ладонь и не отпускает руку* Это наше. Наше животное. Наша семья.",
               "Бери. Будем растить вместе. Как детей. Почти."},
         {"*ставит яйцо перед тобой и смотрит* Заботься о нём. И обо мне.",
               "*улыбается уголком рта* У нас теперь есть кто-то, кого можно кормить"}
   };

   private static final String[][] PET_LINES = new String[][]{
         {"...|*смотрит на животное*", "*садится рядом и просто смотрит*"},
         {"*присел рядом с животным* оно не убегает от меня... странно",
               "*тихо* оно тебе нравится?.."},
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

   private static String pick(Random random, String entry) {
      String[] parts = entry.split("\\|");
      return parts[random.nextInt(parts.length)];
   }

   /** Просит принести яйцо: это отдельный вид подарка. */
   public void giveEgg(class_1657 player, KnockerItems items, KnockerEntity knocker) {
      if (player == null) {
         return;
      }
      class_1799 egg = new class_1799(randomEgg(this.random), 1 + this.random.nextInt(2));
      String line = pick(this.random, EGG_LINES[knocker.getPhase().ordinal()]);
      items.deliver(player, List.of(egg), line);
      knocker.rememberEvent("я принёс ей яйцо, чтобы у неё было живое существо рядом");
      knocker.spawnParticles(net.minecraft.class_2398.field_11201, 6);
   }

   /** Приносит животное и выпускает его рядом — живой подарок. */
   public void spawnPet(class_1657 player, KnockerItems items, KnockerEntity knocker) {
      if (player == null || knocker.method_37908().method_8608()) {
         return;
      }
      class_1799 egg = new class_1799(randomEgg(this.random), 1);
      String line = pick(this.random, PET_LINES[knocker.getPhase().ordinal()]);
      // Яйцо всё равно отдаём: если призыв не сработает, у неё останется предмет.
      items.deliver(player, List.of(egg), line);
      useEggOnGround(player, egg, knocker);
      knocker.rememberEvent("я привёл ей живое существо");
   }

   /** Применяет яйцо призыва к земле рядом с игроком, как если бы она сама его использовала. */
   private void useEggOnGround(class_1657 player, class_1799 egg, KnockerEntity knocker) {
      class_1937 world = knocker.method_37908();
      if (!(world instanceof class_3218 server)) {
         return;
      }
      class_243 behind = player.method_19538().method_1020(player.method_5828(1.0F).method_1021(1.6));
      try {
         egg.method_7840(server, player, net.minecraft.class_1268.field_5808);
      } catch (Throwable ignored) {
         // Молча: яйцо уже у неё в ногах, она сможет использовать его сама.
      }
   }

   /** Описание для модели: чтобы ИИ знал, что можно попросить яйцо или животное. */
   public static String promptHint() {
      return "Если она просит питомца, животное, котика, собаку или «кого-нибудь живого» — "
            + "используй [действие: животное]. Если просит яйцо — [действие: яйцо].";
   }

   /** Список названий для отладки. */
   public static List<String> eggNames() {
      List<String> names = new ArrayList<>();
      for (class_1792 item : SPAWN_EGGS) {
         names.add(item.method_6368().getString());
      }
      return names;
   }
}
