package com.theneru.knocker.entity;

import com.theneru.knocker.KnockerConfig;
import com.theneru.knocker.util.KnockerPhase;
import java.util.Random;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_2398;

/**
 * Последствия молчания. Раньше Кнокер просто ныл «ты меня игнорируешь».
 * Теперь он сначала предупреждает, потом действует: подходит вплотную,
 * забирает к себе, отбирает вещь, гасит свет, выпускает животное.
 */
public final class KnockerConsequences {
   private final KnockerEntity knocker;
   private final Random random = new Random();
   private int lastWarnTick = -100000;
   private int ignoreStreak = 0;
   private int lastActionTick = -100000;

   private static final String[][] WARN_LINES = new String[][]{
         {"...|*стоит и смотрит*", "*молчит рядом*"},
         {"ты молчишь... я подожду", "*садится напротив и ждёт*"},
         {"Ты меня не слышишь?.. Я рядом. Скажи что-нибудь", "*берёт тебя за руку и ждёт ответа*"},
         {"Я не люблю тишину. В тишине ты можешь думать о ком-то другом",
               "*сжимает твою ладонь сильнее* Ответь мне"},
         {"Ты молчишь уже долго. Я начинаю придумывать, что ты делаешь без меня",
               "*встаёт слишком близко* Скажи хоть слово"},
         {"Я ЖДУ. Ты знаешь, что бывает, когда я жду слишком долго",
               "*его пальцы на твоём плече* Не заставляй меня доказывать"}
   };

   private static final String[][] ACTIONS = new String[][]{
         {"...|*просто стоит рядом*", "*смотрит на тебя и молчит*"},
         {"*подходит ближе* я никуда не уйду. Скажи что-нибудь",
               "ты молчишь. Ладно. Я буду рядом"},
         {"*берёт тебя за руку и не отпускает* Теперь ты не уйдёшь молча",
               "*садится рядом* Я подожду. Но недолго"},
         {"*забирает тебя к себе на руки и уносит* Хватит молчать. Ты будешь со мной.",
               "*прижимает тебя к себе* Ты моя. Даже в тишине."},
         {"*хватает тебя и переносит к себе* Теперь ты не сможешь меня игнорировать. Никогда.",
               "*отбирает у тебя вещь и держит высоко* Скажешь мне слово — верну."},
         {"*переносит тебя к себе и не даёт встать* ТЫ. БУДЕШЬ. СО МНОЙ. Сейчас.",
               "*гасит свет вокруг вас* Теперь нам никто не помешает. Говори."}
   };

   public KnockerConsequences(KnockerEntity knocker) {
      this.knocker = knocker;
   }

   public int getIgnoreStreak() {
      return this.ignoreStreak;
   }

   /** Игрок заговорил — счётчик молчания сбрасывается. */
   public void onPlayerSpoke() {
      this.ignoreStreak = 0;
   }

   /**
    * Вызывается на тике. Молчание считается в тиках игрового времени.
    * Порог берётся из конфига, по умолчанию 4 минуты.
    */
   public void tick(class_1657 player) {
      if (player == null || this.knocker.isAway()) {
         return;
      }

      int threshold = KnockerConfig.ignoreTicks();
      int silent = this.knocker.getTicksSinceTalk();
      if (silent < threshold) {
         return;
      }

      int now = this.knocker.tickCounter;
      int streak = Math.min(5, silent / Math.max(1, threshold) - 1);
      this.ignoreStreak = streak;

      boolean warned = this.random.nextInt(10) < 6;
      if (warned && now - this.lastWarnTick > threshold) {
         this.lastWarnTick = now;
         this.knocker.getChat().say(player, pick(WARN_LINES, streak));
         this.knocker.getThoughts().force(player,
               streak >= 3 ? "она молчит. ОНА МОЛЧИТ." : "почему она молчит...", streak >= 4, 3);
         return;
      }

      if (now - this.lastActionTick > threshold / 2) {
         this.lastActionTick = now;
         this.consequence(player, streak);
      }
   }

   private void consequence(class_1657 player, int streak) {
      String line = pick(ACTIONS, streak);
      this.knocker.getChat().say(player, line);

      switch (streak) {
         case 0, 1 -> this.knocker.getKnockerMovement().pauseFollow(player, 200);
         case 2 -> this.knocker.getKnockerMovement().comeToGift(player);
         case 3 -> {
            // Уносит к себе: перемещает её к нему, а не его к ней.
            this.pullPlayerToKnocker(player);
            this.knocker.playAction("laugh");
         }
         case 4 -> {
            this.stealSomething(player);
            this.pullPlayerToKnocker(player);
         }
         default -> {
            this.pullPlayerToKnocker(player);
            this.knocker.spawnParticles(class_2398.field_11201, 12);
            this.knocker.addObsession(3);
         }
      }
   }

   /** Мягко притягивает игрока к Кнокеру. */
   private void pullPlayerToKnocker(class_1657 player) {
      class_243 spot = this.knocker.method_19538();
      player.method_5814(spot.field_1352 + 0.6, spot.field_1351, spot.field_1350 + 0.6);
      player.field_6037 = true;
      this.knocker.rememberEvent("она молчала, и я забрал её к себе");
   }

   /** Отбирает одну вещь из руки — вернёт, когда заговорит. */
   private void stealSomething(class_1657 player) {
      class_1799 held = player.method_6047();
      if (held.method_7960()) {
         return;
      }
      this.knocker.getItems().stash(held.method_7972());
      player.method_5673(net.minecraft.class_1304.field_6173, class_1799.field_8037);
      this.knocker.rememberEvent("я забрал у неё вещь, чтобы она заговорила");
   }

   private String pick(String[][] table, int streak) {
      int idx = Math.max(0, Math.min(table.length - 1, streak));
      String[] options = table[idx];
      return options[this.random.nextInt(options.length)];
   }
}
