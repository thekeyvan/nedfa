// Same seasonal experience as the native iOS app. Hidden from the usual course so that
// learner progress and scheduled cards are unchanged by this temporary feature.
export const holidayHref = '/leren/feestdagen';
const calendar = new Intl.DateTimeFormat('en-GB', {timeZone: 'Europe/Amsterdam', month: 'numeric', day: 'numeric'});

export function isHolidayFeatured(date = new Date()) {
  const parts = calendar.formatToParts(date);
  const month = Number(parts.find(part => part.type === 'month')?.value);
  const day = Number(parts.find(part => part.type === 'day')?.value);
  return (month === 12 && day >= 20) || (month === 1 && day <= 4);
}

export const christmas = [
  {
    "nl": "Kerstmis",
    "fa": "کریسمس"
  },
  {
    "nl": "de kerstboom",
    "fa": "درخت کریسمس"
  },
  {
    "nl": "de kerstman",
    "fa": "بابانوئل"
  },
  {
    "nl": "het kerstcadeau",
    "fa": "هدیه کریسمس"
  },
  {
    "nl": "het kerstdiner",
    "fa": "شام کریسمس"
  },
  {
    "nl": "Fijne kerstdagen!",
    "fa": "کریسمس مبارک!"
  },
  {
    "nl": "Fijne feestdagen!",
    "fa": "تعطیلات خوبی داشته باشی!"
  },
  {
    "nl": "Wat doen jullie met kerst?",
    "fa": "برای کریسمس چه کار می‌کنید؟"
  },
  {
    "nl": "We eten samen met de familie.",
    "fa": "با خانواده با هم غذا می‌خوریم."
  },
  {
    "nl": "Wat een mooie kerstboom!",
    "fa": "چه درخت کریسمس قشنگی!"
  }
];

export const newYear = [
  {
    "nl": "Oudejaarsavond",
    "fa": "شب آخر سال"
  },
  {
    "nl": "Nieuwjaarsdag",
    "fa": "روز اول سال نو"
  },
  {
    "nl": "de oliebol",
    "fa": "شیرینی گرد سرخ‌شدهٔ هلندی"
  },
  {
    "nl": "het vuurwerk",
    "fa": "آتش‌بازی"
  },
  {
    "nl": "aftellen",
    "fa": "شمارش معکوس کردن"
  },
  {
    "nl": "middernacht",
    "fa": "نیمه‌شب"
  },
  {
    "nl": "proosten",
    "fa": "به سلامتی نوشیدن"
  },
  {
    "nl": "het goede voornemen",
    "fa": "تصمیم یا هدف خوب برای سال نو"
  },
  {
    "nl": "Gelukkig nieuwjaar!",
    "fa": "سال نو مبارک!"
  },
  {
    "nl": "De beste wensen!",
    "fa": "بهترین آرزوها برای سال نو!"
  },
  {
    "nl": "Proost!",
    "fa": "به سلامتی!"
  },
  {
    "nl": "Tot volgend jaar!",
    "fa": "تا سال دیگه!"
  }
];

export const chapters = [
  {
    "id": "invitation",
    "title": "De uitnodiging",
    "subtitle": "یک دعوت دوستانه",
    "turns": [
      {
        "question": {
          "nl": "Kom je op oudejaarsavond bij ons?",
          "fa": "شب سال نو میای خونهٔ ما؟"
        },
        "choices": [
          {
            "line": {
              "nl": "Ja, gezellig! Hoe laat?",
              "fa": "آره، چه خوب! ساعت چند؟"
            },
            "reply": {
              "nl": "Om acht uur. Tot dan!",
              "fa": "ساعت هشت. تا اون موقع!"
            }
          },
          {
            "line": {
              "nl": "Leuk! Mag ik iets meenemen?",
              "fa": "چه خوب! چیزی با خودم بیارم؟"
            },
            "reply": {
              "nl": "Graag, neem iets lekkers mee.",
              "fa": "با کمال میل، یه چیز خوشمزه بیار."
            }
          }
        ]
      },
      {
        "question": {
          "nl": "Wat neem je mee?",
          "fa": "چی با خودت میاری؟"
        },
        "choices": [
          {
            "line": {
              "nl": "Ik neem oliebollen mee.",
              "fa": "اولی‌بولن میارم."
            },
            "reply": {
              "nl": "Heerlijk, dank je!",
              "fa": "عالیه، مرسی!"
            }
          },
          {
            "line": {
              "nl": "Ik neem iets te drinken mee.",
              "fa": "یه چیزی برای نوشیدن میارم."
            },
            "reply": {
              "nl": "Prima, tot vanavond!",
              "fa": "عالیه، تا امشب!"
            }
          }
        ]
      }
    ]
  },
  {
    "id": "table",
    "title": "Aan tafel",
    "subtitle": "سر میز مهمونی",
    "turns": [
      {
        "question": {
          "nl": "Wil je nog een oliebol?",
          "fa": "یه اولی‌بول دیگه می‌خوای؟"
        },
        "choices": [
          {
            "line": {
              "nl": "Ja, graag!",
              "fa": "بله، ممنون!"
            },
            "reply": {
              "nl": "Alsjeblieft. Eet smakelijk!",
              "fa": "بفرما. نوش جان!"
            }
          },
          {
            "line": {
              "nl": "Nee, dank je. Ik zit vol.",
              "fa": "نه، ممنون. سیرم."
            },
            "reply": {
              "nl": "Geen probleem!",
              "fa": "اشکالی نداره!"
            }
          }
        ]
      },
      {
        "question": {
          "nl": "Heb je goede voornemens?",
          "fa": "برای سال نو هدفی داری؟"
        },
        "choices": [
          {
            "line": {
              "nl": "Ik wil beter Nederlands spreken.",
              "fa": "می‌خوام هلندی رو بهتر صحبت کنم."
            },
            "reply": {
              "nl": "Wat een mooi doel!",
              "fa": "چه هدف خوبی!"
            }
          },
          {
            "line": {
              "nl": "Ik wil meer sporten.",
              "fa": "می‌خوام بیشتر ورزش کنم."
            },
            "reply": {
              "nl": "Goed idee!",
              "fa": "ایدهٔ خوبیه!"
            }
          }
        ]
      }
    ]
  },
  {
    "id": "midnight",
    "title": "Bijna twaalf!",
    "subtitle": "شمارش معکوس و جشن",
    "turns": [
      {
        "question": {
          "nl": "Het is bijna twaalf uur. Tel je mee?",
          "fa": "تقریباً ساعت دوازده‌ست. با ما می‌شمری؟"
        },
        "choices": [
          {
            "line": {
              "nl": "Ja! Drie, twee, één!",
              "fa": "آره! سه، دو، یک!"
            },
            "reply": {
              "nl": "Gelukkig nieuwjaar!",
              "fa": "سال نو مبارک!"
            }
          },
          {
            "line": {
              "nl": "Natuurlijk, laten we aftellen!",
              "fa": "حتماً، بیا شمارش معکوس کنیم!"
            },
            "reply": {
              "nl": "Drie, twee, één!",
              "fa": "سه، دو، یک!"
            }
          }
        ]
      },
      {
        "question": {
          "nl": "Gelukkig nieuwjaar!",
          "fa": "سال نو مبارک!"
        },
        "choices": [
          {
            "line": {
              "nl": "Jij ook! De beste wensen!",
              "fa": "تو هم همین‌طور! بهترین آرزوها!"
            },
            "reply": {
              "nl": "Dank je. Proost!",
              "fa": "مرسی. به سلامتی!"
            }
          },
          {
            "line": {
              "nl": "Dank je, een heel fijn nieuwjaar!",
              "fa": "مرسی، سال نوی خیلی خوبی داشته باشی!"
            },
            "reply": {
              "nl": "Voor jou ook!",
              "fa": "برای تو هم همین‌طور!"
            }
          }
        ]
      }
    ]
  }
];

export const quiz = [
  {
    "prompt": "Het is 25 december. Wat zeg je?",
    "fa": "۲۵ دسامبره. چی می‌گی؟",
    "choices": [
      "Gelukkig nieuwjaar!",
      "Fijne kerstdagen!",
      "Eet smakelijk!"
    ],
    "correct": 1
  },
  {
    "prompt": "Je zit vol. Wat zeg je?",
    "fa": "سیر شدی. مؤدبانه چی می‌گی؟",
    "choices": [
      "Nee, dank je. Ik zit vol.",
      "Hoe laat begint het?",
      "Ja, graag nog één!"
    ],
    "correct": 0
  },
  {
    "prompt": "Het is middernacht op 31 december.",
    "fa": "نیمه‌شب سال نو شده. چی می‌گی؟",
    "choices": [
      "Tot morgen!",
      "Fijne kerstdagen!",
      "Gelukkig nieuwjaar!"
    ],
    "correct": 2
  }
];

