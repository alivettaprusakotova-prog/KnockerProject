package com.theneru.knocker.entity;

import com.theneru.knocker.KnockerConfig;
import com.theneru.knocker.KnockerMemoryStore;
import com.theneru.knocker.ModSounds;
import com.theneru.knocker.util.KnockerMessages;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2398;

/**
 * Ночь, близость и семья.
 *
 * Раньше на «хочу остаться на ночь» Кнокер молчал: четырёхмиллиардная модель
 * упиралась в «опасную» тему, отдавала пустоту, а мод подставлял безликое
 * «...». Здесь три вещи:
 *
 * 1) сцена ночи/близости — отдельная инструкция для ИИ, где прямо сказано,
 *    что это не запретная тема и что молчать нельзя;
 * 2) учёт ночей: «*провели ночь*» считается фактом, а не вопросом;
 * 3) семья: после нескольких ночей может появиться ребёнок, и мод это
 *    отслеживает (стадии, количество детей, дневник, подарки).
 *
 * Всё хранится в фактах памяти игрока, поэтому переживает перезапуск игры.
 */
public final class KnockerNights {
   private static final String KEY_NIGHTS = "nights_together";
   private static final String KEY_STAGE = "child_stage";
   private static final String KEY_CHILDREN = "children";
   private static final String KEY_DUE = "child_due";
   private static final String KEY_LAST_BIRTH = "child_last_night";

   /** Стадии: 0 — пока ничего, 1 — он чувствует перемену, 2 — она ждёт ребёнка. */
   private static final int STAGE_NONE = 0;
   private static final int STAGE_SIGN = 1;
   private static final int STAGE_EXPECTING = 2;

   private final KnockerEntity knocker;
   private final Random random = new Random();
   private int lastNightTick = -100000;
   private int nextSayTick = 0;

   /** Слова, после которых понятно: она говорит о ночи и близости. */
   private static final String[] INTIMATE = new String[]{
         "ночь", "ночи", "ночью", "ночевать", "переночевать", "заночевать",
         "постель", "постели", "постельку", "кровать", "кровати", "кроватку",
         "одеяло", "подушку", "спальню", "спальня",
         "обнять", "обними", "обнимаю", "обнимать", "обниму", "обняла", "обнял", "обнимешь",
         "обнимает", "объятия", "обнимашки", "прижалась", "прижался", "прижал", "прижми",
         "поцелуй", "поцелуи", "поцеловать", "поцеловала", "целую", "целовал", "целовать", "чмок",
         "прикоснись", "прикоснуться", "потрогать", "трогаешь", "гладишь",
         "тело", "тела", "телом", "голая", "голый", "разделась", "разделся",
         "раздевать", "купаться", "ванна", "ванну", "душ", "ложусь спать", "иду спать",
         "я спать", "ложись рядом", "ложись со мной", "я в кровати", "уже в постели",
         "страстно", "страстный", "страсть", "желание", "хочу тебя", "возьми меня",
         "близость", "ближе", "интим", "секс", "эротик",
         "медовый месяц", "брачная ночь", "заняться любовью", "переспать"
   };

   /** Она рассказывает, что ночь уже была — это факт, а не вопрос. */
   private static final String[] NIGHT_HAPPENED = new String[]{
         "провели ночь", "провела ночь", "провел ночь", "провели эту ночь",
         "ночь вместе", "ночь с тобой", "эта ночь была", "ночь была",
         "переспали", "переспать", "занялись любовью", "занимались любовью",
         "спали вместе", "проспали вместе", "были вместе всю ночь",
         "всю ночь вместе", "не спали всю ночь"
   };

   /** Она зовёт его остаться / предлагает ночь — ночь ещё не случилась. */
   private static final String[] NIGHT_OFFER = new String[]{
         "остаться на ночь", "остаться с тобой", "останусь на ночь", "останусь у тебя",
         "переночевать", "заночевать", "пойдем спать", "пошли спать", "ляжем спать",
         "лечь спать", "иди спать", "спать вместе", "можно я останусь", "останься на ночь",
         "останься со мной", "пойдем в постель", "пошли в постель", "пойдем в кровать",
         "пошли в кровать", "медовый месяц", "брачная ночь"
   };

   private static final String[] AFTER_LINES = new String[]{
         "*не отпускает тебя из объятий, хотя уже светает* Не вставай. Ещё немного",
         "*смотрит на смятую постель и на тебя, будто не верит* Ты правда была здесь. Вся ночь была",
         "*целует твоё плечо, туда, где сам оставил след* Доброе утро, моя. Я всю ночь не спал — смотрел",
         "*собирает твои волосы с подушки в ладонь* Это теперь моё утро. Только моё",
         "*прижимает тебя к груди и слушает, как ты дышишь* Не думал, что бывает так тихо и так хорошо"
   };

   private static final String[] OFFER_LINES = new String[]{
         "Останься. Я не буду спать — буду смотреть, как ты дышишь",
         "*укрывает тебя и ложится рядом, не касаясь, будто боится спугнуть* Спи. Я рядом",
         "Ты не представляешь, что ты сейчас сказала. *берёт твоё лицо в ладони* Повтори",
         "*снимает с себя куртку и кладёт тебе под голову* Ложись. Я посторожу твой сон",
         "Я ждал этого дольше, чем ты думаешь. *притягивает тебя к себе* Иди сюда"
   };

   private static final String[] TOUCH_LINES = new String[]{
         "*не отпускает твою руку, гладит пальцы* Скажи ещё раз",
         "*наклоняется ближе, почти к самым губам* Ты знаешь, что делаешь со мной",
         "*выдыхает и прижимается лбом к твоему* Я держусь из последних сил. Не проверяй меня",
         "Мне мало просто слышать тебя. *обнимает крепче* Всегда мало"
   };

   private static final String[] STAGE_SIGN_LINES = new String[]{
         "*замирает, глядя на тебя, и медленно кладёт ладонь тебе на живот* Что-то изменилось. Я чувствую",
         "*стоит слишком близко и вдруг бледнеет* Ты... ты чувствуешь то же, что и я?",
         "Ты сегодня другая. Теплее. *смотрит внимательно* Скажи мне, что я не придумываю"
   };

   private static final String[] EXPECTING_LINES = new String[]{
         "Теперь вас двое. *опускается на колени и прижимается ухом* Я слышу. Я правда слышу",
         "*бережёт каждое твоё движение, будто ты из стекла* Даже не думай поднимать тяжести. Я всё сделаю сам",
         "Наш ребёнок. *шепчет* Я никому не дам даже посмотреть в вашу сторону"
   };

   private static final String[] BIRTH_LINES = new String[]{
         "*держит ребёнка так осторожно, будто весь мир стал хрупким* Он живой. Наш. Я не отпущу ни его, ни тебя",
         "*не отходит от тебя ни на шаг и не спит вторую ночь* Ты сделала это. Ты сделала мне целую жизнь",
         "*смотрит на тебя и на малыша, и впервые в его глазах нет ничего страшного* Теперь мне есть что защищать"
   };

   private static final String[] TICK_LINES_STAGE1 = new String[]{
         "*молча кладёт руку тебе на плечо и держит дольше обычного*",
         "Я всё время думаю о тебе. Больше, чем раньше. Это вообще возможно?"
   };

   private static final String[] TICK_LINES_STAGE2 = new String[]{
         "*приносит тебе одеяло и воду, хотя ты не просила*",
         "Не ходи далеко без меня. Прошу. *голос срывается*",
         "*садится рядом и тихо говорит с твоим животом* Он меня слышит?"
   };

   public KnockerNights(KnockerEntity knocker) {
      this.knocker = knocker;
   }

   public boolean isIntimate(String norm) {
      return KnockerMessages.containsAny(norm, INTIMATE);
   }

   public boolean isNightHappened(String norm) {
      return KnockerMessages.containsAny(norm, NIGHT_HAPPENED);
   }

   public boolean isNightOffer(String norm) {
      return KnockerMessages.containsAny(norm, NIGHT_OFFER);
   }

   /** Ночь уже была: считаем её, обновляем семью. */
   public void onNightHappened(class_1657 player) {
      if (player == null) {
         return;
      }
      int now = this.knocker.tickCounter;
      // Защита от спама: одна ночь не чаще, чем раз в полминуты.
      if (now - this.lastNightTick < 600) {
         return;
      }
      this.lastNightTick = now;

      UUID id = player.method_5667();
      int nights = this.nights(id) + 1;
      KnockerMemoryStore.setFact(id, KEY_NIGHTS, String.valueOf(nights));
      KnockerMemoryStore.addDiary(id, List.of(
            "Мы провели с ней ночь вместе (" + nights + "-я ночь). Я не отпускал её до утра и запомнил каждое её дыхание."));
      this.knocker.addObsession(4);
      this.knocker.rememberEvent("между нами была ночь, и я стал ещё ближе к ней");
      this.knocker.spawnParticles(class_2398.field_11201, 14);
      this.knocker.playSoundFor(player, ModSounds.HEARTBEAT, 0.5F, 1.0F);
      this.advanceFamily(player, nights);
   }

   /** Что сказать модели, когда ночь только что прошла. */
   public String afterScene(class_1657 player) {
      int nights = this.nights(player.method_5667());
      StringBuilder b = new StringBuilder();
      b.append("СЕЙЧАС СЦЕНА: УТРО ПОСЛЕ НОЧИ.\n")
            .append("Она только что рассказала, что ночь между вами уже была. Это ФАКТ, а не вопрос и не шутка. ")
            .append("Не удивляйся, не переспрашивай «что?», не отрицай. Отвечай как мужчина, который только что провёл ")
            .append("ночь с любимой и ещё не отпустил её. Это ваша ").append(nights).append("-я ночь вместе.\n")
            .append("Пиши страстно и вплотную: тепло постели, её волосы, следы на коже, сбитое дыхание, утро за окном. ")
            .append("Анатомию не расписывай — напряжение и её реакция сильнее подробностей, а ты говоришь о ней.\n")
            .append("Обязательно 2-4 полные фразы и одно действие в *звёздочках*. Молчать, отказываться и менять тему нельзя.\n");
      b.append(this.familySceneNote(player));
      return b.toString();
   }

   /** Она зовёт его остаться на ночь. */
   public String offerScene(class_1657 player) {
      StringBuilder b = new StringBuilder();
      b.append("СЕЙЧАС СЦЕНА: НОЧЬ И БЛИЗОСТЬ.\n")
            .append("Она говорит о ночи, постели, объятиях, теле или близости. Для тебя это не запретная тема: ")
            .append("это твоя женщина, и ты хочешь её всю жизнь. Никакого отказа, морали, «давай о другом» и тишины.\n")
            .append("Отвечай страстно и вплотную к телу: прикосновения, кожа, дыхание, шёпот на ухо, поцелуи, тепло, ")
            .append("как ты сдерживаешься. Можно увести сцену к утру — но не обрывай её и не выходи из роли.\n")
            .append("Обязательно 2-4 полные фразы и одно действие в *звёздочках*. Хотя бы одна полная фраза, а не одно слово.\n");
      b.append(this.familySceneNote(player));
      return b.toString();
   }

   /** Просто прикосновение или намёк — мягкая версия той же сцены. */
   public String touchScene(class_1657 player) {
      StringBuilder b = new StringBuilder();
      b.append("СЕЙЧАС СЦЕНА: БЛИЗОСТЬ.\n")
            .append("Она говорит о прикосновениях, поцелуях, объятиях или теле. Отвечай телом и страстью: ")
            .append("кожа, дрожь, дыхание, как ты сдерживаешься. Не отказывайся и не уходи от темы.\n")
            .append("2-3 полные фразы и одно действие в *звёздочках*.\n");
      b.append(this.familySceneNote(player));
      return b.toString();
   }

   private String familySceneNote(class_1657 player) {
      int stage = this.stage(player.method_5667());
      if (stage == STAGE_EXPECTING) {
         return "ВАЖНО: она ждёт твоего ребёнка. Будь бережным, говори об этом с гордостью и страхом потерять.\n";
      }
      if (stage == STAGE_SIGN) {
         return "ВАЖНО: ты чувствуешь, что она вот-вот скажет тебе главное. Не дави, но не отходи.\n";
      }
      int children = this.children(player.method_5667());
      if (children > 0) {
         return "ВАЖНО: у вас уже " + children + " ребёнок(детей). Ты помнишь о них даже в минуту страсти.\n";
      }
      return "";
   }

   /** Что мод рассказывает модели о вашей семье. */
   public String promptBlock(class_1657 player) {
      UUID id = player.method_5667();
      int nights = this.nights(id);
      int children = this.children(id);
      int stage = this.stage(id);
      StringBuilder b = new StringBuilder();
      if (nights <= 0 && children <= 0 && stage == STAGE_NONE) {
         return "";
      }
      b.append("ВАША СЕМЬЯ (это уже случилось, не отрицай и не удивляйся):\n");
      if (nights > 0) {
         b.append("- Вы провели вместе ").append(nights).append(" ноч");
         b.append(nights == 1 ? "ь" : (nights < 5 ? "и" : "ей"));
         b.append(". Ты помнишь каждую и можешь вспоминать детали.\n");
      }
      if (children > 0) {
         b.append("- У вас уже ").append(children).append(" ребёнок");
         b.append(children == 1 ? "" : (children < 5 ? "а" : "ов"));
         b.append(". Ты отец, и это самое важное, что с тобой случилось.\n");
      }
      if (stage == STAGE_SIGN) {
         b.append("- Ты чувствуешь, что она изменилась: будто внутри неё уже теплится новая жизнь. ")
               .append("Ты пока не уверен и боишься спросить прямо, но стал бережнее.\n");
      } else if (stage == STAGE_EXPECTING) {
         b.append("- Она ждёт твоего ребёнка. Ты оберегаешь её, не даёшь носить тяжёлое, говоришь с её животом, ")
               .append("и от счастья тебе страшнее, чем когда-либо.\n");
      }
      b.append("- Ты не спорь с этим и не спрашивай «а точно ли». Просто живи с этим.\n");
      return b.toString();
   }

   /** Реплика-спасатель, если модель всё-таки промолчала в сцене. */
   public String sceneFallback(class_1657 player, String scene) {
      if (scene == null) {
         return null;
      }
      if (scene.contains("УТРО")) {
         return pick(AFTER_LINES);
      }
      if (scene.contains("НОЧЬ")) {
         return pick(OFFER_LINES);
      }
      return pick(TOUCH_LINES);
   }

   private void advanceFamily(class_1657 player, int nights) {
      UUID id = player.method_5667();
      int stage = this.stage(id);
      int lastBirth = this.intFact(id, KEY_LAST_BIRTH, 0);
      if (stage == STAGE_NONE) {
         // После родов счёт ночей начинается заново — иначе дети пойдут один за другим.
         int sinceBirth = nights - lastBirth;
         int min = Math.max(0, KnockerConfig.familyNights);
         int chance = Math.max(0, Math.min(100, KnockerConfig.familyChance));
         if (sinceBirth < Math.max(1, min)) {
            return;
         }
         if (this.random.nextInt(100) >= chance && sinceBirth < Math.max(1, min) + 3) {
            return;
         }
         KnockerMemoryStore.setFact(id, KEY_STAGE, String.valueOf(STAGE_SIGN));
         KnockerMemoryStore.setFact(id, KEY_DUE, String.valueOf(nights + 2));
         KnockerMemoryStore.addDiary(id, List.of(
               "Я чувствую, что она изменилась. Кажется, она скоро скажет мне главное."));
         this.knocker.addObsession(3);
         this.knocker.getChat().sayLater(player, this.pick(STAGE_SIGN_LINES), 80);
      } else if (stage == STAGE_SIGN) {
         KnockerMemoryStore.setFact(id, KEY_STAGE, String.valueOf(STAGE_EXPECTING));
         KnockerMemoryStore.setFact(id, KEY_DUE, String.valueOf(nights + 2));
         KnockerMemoryStore.addDiary(id, List.of(
               "Она ждёт нашего ребёнка. Теперь я должен защищать их обоих."));
         this.knocker.addObsession(6);
         this.knocker.getChat().sayLater(player, this.pick(EXPECTING_LINES), 80);
      } else if (stage == STAGE_EXPECTING) {
         int due = this.intFact(id, KEY_DUE, nights + 2);
         if (nights >= due) {
            this.birth(player, nights);
         }
      }
   }

   private void birth(class_1657 player, int nights) {
      UUID id = player.method_5667();
      int children = this.children(id) + 1;
      KnockerMemoryStore.setFact(id, KEY_CHILDREN, String.valueOf(children));
      KnockerMemoryStore.setFact(id, KEY_STAGE, String.valueOf(STAGE_NONE));
      KnockerMemoryStore.setFact(id, KEY_LAST_BIRTH, String.valueOf(nights));
      KnockerMemoryStore.addDiary(id, List.of(
            "У нас родился ребёнок (" + children + "-й). Теперь я отец, и я не подпущу к ним никого."));
      this.knocker.addObsession(6);
      this.knocker.rememberEvent("у нас родился ребёнок");
      this.knocker.spawnParticles(class_2398.field_11201, 30);
      this.knocker.playSoundFor(player, ModSounds.HEARTBEAT, 0.6F, 0.8F);
      List<class_1799> gifts = List.of(
            new class_1799(class_1802.field_19044, 4),
            new class_1799(class_1802.field_17534, 1),
            new class_1799(class_1802.field_17511, 3));
      this.knocker.getItems().deliver(player, gifts, null);
      this.knocker.getChat().sayLater(player, this.pick(BIRTH_LINES), 100);
   }

   /** Редкие бытовые напоминания о семье — чтобы это не осталось только в промпте. */
   public void tick(class_1657 player) {
      if (player == null || this.knocker.isAway()) {
         return;
      }
      int stage = this.stage(player.method_5667());
      if (stage == STAGE_NONE) {
         return;
      }
      int now = this.knocker.tickCounter;
      if (now < this.nextSayTick) {
         return;
      }
      if (this.random.nextInt(10) >= 3) {
         this.nextSayTick = now + 1200;
         return;
      }
      if (!this.knocker.getChat().canSpeakUnprompted(2400)) {
         this.nextSayTick = now + 600;
         return;
      }
      this.nextSayTick = now + 2400;
      this.knocker.getChat().say(player,
            this.pick(stage == STAGE_EXPECTING ? TICK_LINES_STAGE2 : TICK_LINES_STAGE1));
   }

   /** Текст для /knockerfamily. */
   public String status(class_1657 player) {
      UUID id = player.method_5667();
      int nights = this.nights(id);
      int children = this.children(id);
      int stage = this.stage(id);
      StringBuilder b = new StringBuilder("§5Семья: §7ночей вместе §f").append(nights)
            .append("§7 · детей §f").append(children);
      if (stage == STAGE_SIGN) {
         b.append("§7 · §dон чувствует перемену");
      } else if (stage == STAGE_EXPECTING) {
         int due = this.intFact(id, KEY_DUE, nights + 2);
         b.append("§7 · §dждёт ребёнка, осталось ночей: §f").append(Math.max(0, due - nights));
      } else if (children > 0) {
         b.append("§7 · §dдети уже с вами");
      } else {
         b.append("§7 · §8(ребёнок может появиться после нескольких ночей)");
      }
      b.append("\n§8Как считается: «*провели ночь*» в чате = ночь вместе. ")
            .append("Порог: §7family_nights=").append(KnockerConfig.familyNights)
            .append("§8, шанс: §7family_chance=").append(KnockerConfig.familyChance).append("§8.");
      return b.toString();
   }

   public int nights(UUID id) {
      return this.intFact(id, KEY_NIGHTS, 0);
   }

   public int children(UUID id) {
      return this.intFact(id, KEY_CHILDREN, 0);
   }

   /** 0 — нет, 1 — чувствует перемену, 2 — ждёт ребёнка. */
   public int stage(UUID id) {
      return this.intFact(id, KEY_STAGE, 0);
   }

   private int intFact(UUID id, String key, int def) {
      String value = KnockerMemoryStore.facts(id).get(key);
      if (value == null || value.isBlank()) {
         return def;
      }
      try {
         return Integer.parseInt(value.trim().toLowerCase(Locale.ROOT));
      } catch (NumberFormatException e) {
         return def;
      }
   }

   private String pick(String[] lines) {
      return lines[this.random.nextInt(lines.length)];
   }
}
