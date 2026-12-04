#!/usr/bin/env python3
"""Builds res/raw/watchface.xml for the Velthon watch face (Watch Face Format v2).

Layout on a 450 x 450 round screen, same idea as the Velthon lock screen:
  top line      date . temperature | battery
  (option)      Coptic date, in gold
  clock         big condensed numbers, cut straight at the bottom with a gold line on the cut
  verse         verse of the day (English or Arabic) and its reference in gold
  bottom        next calendar event (a complication: the watch's own calendar by default)
Ambient (always-on): only the clock, dimmed, and the gold line.
"""
import json, textwrap, html, os

HERE = os.path.dirname(os.path.abspath(__file__))
src = json.load(open('/home/claude/velthon-launcher/app/assets/bible_verses.json'))
short = [v for v in src if len(v['en']) <= 96 and len(v['ar']) <= 92]
VERSES = short[::6][:60]          # 60 verses, spread over the book list; one a day, round the year

W = H = 450
THEMES = [  # id, label, background, accent
    ("midnight", "Midnight", "#FF0F1420", "#FFF2B640"),
    ("charcoal", "Charcoal", "#FF1E2024", "#FFF2B640"),
    ("navy",     "Navy",     "#FF1B2A4A", "#FFF2B640"),
    ("forest",   "Forest",   "#FF1E3A2F", "#FFE9C46A"),
    ("plum",     "Plum",     "#FF3B2442", "#FFF2B640"),
    ("black",    "Black",    "#FF000000", "#FFF2B640"),
]
BG = "[CONFIGURATION.theme.0]"
GOLD = "[CONFIGURATION.theme.1]"
COPTIC_EN = ["Thout", "Paopi", "Hathor", "Kiahk", "Toba", "Amshir", "Baramhat", "Baramouda", "Bashans", "Paona", "Epep", "Mesra", "Nasie"]
COPTIC_AR = ["توت", "بابه", "هاتور", "كيهك", "طوبة", "أمشير", "برمهات", "برمودة", "بشنس", "بؤونة", "أبيب", "مسرى", "نسيء"]

def esc(s): return html.escape(s, quote=True)

def text(x, y, w, h, size, color, template_or_text, params=(), font="SYNC_TO_DEVICE", weight="NORMAL", align="CENTER", ambient_hide=True):
    p = ''.join('<Parameter expression="%s"/>' % esc(e) for e in params)
    body = '<Template>%s%s</Template>' % (esc(template_or_text), p) if params else esc(template_or_text)
    v = '<Variant mode="AMBIENT" target="alpha" value="0"/>' if ambient_hide else ''
    return ('<PartText x="%s" y="%s" width="%s" height="%s">%s<Text align="%s" ellipsis="TRUE">'
            '<Font family="%s" size="%s" weight="%s" color="%s">%s</Font></Text></PartText>'
            % (x, y, w, h, v, align, font, size, weight, color, body))

# --- the Coptic date, all in one expression (no code in a watch face) -------------------------------
# r = year mod 4; the Coptic year starts on 11 September (day 254), or the 12th (day 255) before a
# Gregorian leap year and in a leap year.  start = 254 + floor(|r - 1.5|);  before it, the day count
# carries over from last year: offset = 111 - floor((3 - r) / 3).
R = "([YEAR] % 4)"
START = "(254 + floor(abs(%s - 1.5)))" % R
OFFSET = "(111 - floor((3 - %s) / 3))" % R
AFTER = "clamp([DAY_OF_YEAR] - %s + 1, 0, 1)" % START
CDOY = "(%s * ([DAY_OF_YEAR] - %s) + (1 - %s) * ([DAY_OF_YEAR] - 1 + %s))" % (AFTER, START, AFTER, OFFSET)
CMONTH = "floor(%s / 30)" % CDOY
CDAY = "(%s - 30 * %s + 1)" % (CDOY, CMONTH)
CYEAR = "([YEAR] - 284 + %s)" % AFTER

def coptic_line(lang, y):
    names = COPTIC_AR if lang == 'ar' else COPTIC_EN
    exprs = ''.join('<Expression name="m%s"><![CDATA[%s == %s]]></Expression>' % (i, CMONTH, i) for i in range(13))
    cmp = ''.join('<Compare expression="m%s">%s</Compare>' % (i, text(60, y, 330, 30, 20, GOLD, "%s " + names[i] + " %s", ["round(" + CDAY + ")", "round(" + CYEAR + ")"]))
                  for i in range(13))
    return '<Condition><Expressions>%s</Expressions>%s</Condition>' % (exprs, cmp)

def verse_block(lang, y0):
    exprs = ''.join('<Expression name="v%s"><![CDATA[[DAY_OF_YEAR] %% %s == %s]]></Expression>' % (i, len(VERSES), i) for i in range(len(VERSES)))
    cmps = []
    for i, v in enumerate(VERSES):
        body = v['ar'] if lang == 'ar' else v['en']
        ref = v['ref_ar'] if lang == 'ar' else v['ref_en']
        lines = textwrap.wrap(body, 30 if lang == 'ar' else 32)[:3]
        out, y = [], y0
        for ln in lines:
            out.append(text(45, y, 360, 30, 21, "#FFFFFFFF", ln, font="SYNC_TO_DEVICE"))
            y += 28
        out.append(text(45, y + 2, 360, 26, 17, GOLD, ref, weight="BOLD"))
        cmps.append('<Compare expression="v%s">%s</Compare>' % (i, ''.join(out)))
    return '<Condition><Expressions>%s</Expressions>%s</Condition>' % (exprs, ''.join(cmps))

def scene():
    s = []
    s.append('<PartDraw x="0" y="0" width="%s" height="%s"><Rectangle x="0" y="0" width="%s" height="%s"><Fill color="%s"/></Rectangle></PartDraw>' % (W, H, W, H, BG))
    # top line: Thu, Dec 3 . 7° | 85%
    s.append('<Condition><Expressions><Expression name="wx"><![CDATA[[WEATHER.IS_AVAILABLE]]]></Expression></Expressions>'
             '<Compare expression="wx">%s</Compare><Default>%s</Default></Condition>' % (
        text(40, 58, 370, 34, 23, "#FFFFFFFF", "%s, %s %s  ·  %s°  |  %s%%", ["[DAY_OF_WEEK_S]", "[MONTH_S]", "[DAY]", "[WEATHER.TEMPERATURE]", "[BATTERY_PERCENT]"]),
        text(40, 58, 370, 34, 23, "#FFFFFFFF", "%s, %s %s  |  %s%%", ["[DAY_OF_WEEK_S]", "[MONTH_S]", "[DAY]", "[BATTERY_PERCENT]"])))
    # the Coptic date (a choice in the watch face settings, off by default)
    s.append('<BooleanConfiguration id="coptic"><BooleanOption id="TRUE"><Group name="coptic" x="0" y="0" width="450" height="450"><ListConfiguration id="lang">'
             '<ListOption id="en">%s</ListOption><ListOption id="ar">%s</ListOption></ListConfiguration></Group></BooleanOption></BooleanConfiguration>'
             % (coptic_line('en', 94), coptic_line('ar', 94)))
    # the clock: big numbers, the lower part cut away straight, a gold line on the cut
    s.append('<DigitalClock x="0" y="112" width="%s" height="150"><TimeText format="hh:mm" hourFormat="SYNC_TO_DEVICE" align="CENTER" x="0" y="0" width="%s" height="150">'
             '<Font family="clock_sofia" size="168" color="#FFF2F2F2"/></TimeText></DigitalClock>' % (W, W))
    s.append('<PartDraw x="0" y="218" width="%s" height="60"><Rectangle x="0" y="0" width="%s" height="60"><Fill color="%s"/></Rectangle>'
             '<Variant mode="AMBIENT" target="alpha" value="255"/></PartDraw>' % (W, W, BG))
    s.append('<PartDraw x="70" y="216" width="310" height="5"><RoundRectangle x="0" y="0" width="310" height="5" cornerRadiusX="2" cornerRadiusY="2"><Fill color="%s"/></RoundRectangle></PartDraw>' % GOLD)
    # the verse of the day (on by default)
    s.append('<BooleanConfiguration id="verse"><BooleanOption id="TRUE"><Group name="verse" x="0" y="0" width="450" height="450"><ListConfiguration id="lang">'
             '<ListOption id="en">%s</ListOption><ListOption id="ar">%s</ListOption></ListConfiguration></Group></BooleanOption></BooleanConfiguration>'
             % (verse_block('en', 232), verse_block('ar', 232)))
    # the next event: a complication (the watch's calendar by default; the user can pick another)
    s.append('''<ComplicationSlot slotId="1" x="85" y="356" width="280" height="48" supportedTypes="SHORT_TEXT LONG_TEXT EMPTY" isCustomizable="TRUE">
  <DefaultProviderPolicy defaultSystemProvider="NEXT_EVENT" defaultSystemProviderType="SHORT_TEXT"/>
  <BoundingBox x="0" y="0" width="280" height="48"/>
  <Complication type="SHORT_TEXT">%s</Complication>
  <Complication type="LONG_TEXT">%s</Complication>
  <Variant mode="AMBIENT" target="alpha" value="0"/>
</ComplicationSlot>''' % (
        text(0, 6, 280, 36, 20, "#FFFFFFFF", "%s  %s", ["[COMPLICATION.TEXT]", "[COMPLICATION.TITLE]"], ambient_hide=False),
        text(0, 6, 280, 36, 19, "#FFFFFFFF", "%s", ["[COMPLICATION.TEXT]"], ambient_hide=False)))
    # the VELTHON logo, small, at the bottom edge (hidden on the always-on screen)
    s.append('<PartImage x="212" y="410" width="26" height="26"><Variant mode="AMBIENT" target="alpha" value="0"/><Image resource="velthon_logo"/></PartImage>')
    return '\n'.join(s)

xml = '''<?xml version="1.0" encoding="utf-8"?>
<WatchFace width="%s" height="%s">
  <Metadata key="CLOCK_TYPE" value="DIGITAL"/>
  <Metadata key="PREVIEW_TIME" value="10:08:32"/>
  <UserConfigurations>
    <ColorConfiguration id="theme" displayName="theme_label" defaultValue="midnight">
%s
    </ColorConfiguration>
    <ListConfiguration id="lang" displayName="lang_label" defaultValue="en">
      <ListOption id="en" displayName="lang_en"/>
      <ListOption id="ar" displayName="lang_ar"/>
    </ListConfiguration>
    <BooleanConfiguration id="verse" displayName="verse_label" defaultValue="TRUE"/>
    <BooleanConfiguration id="coptic" displayName="coptic_label" defaultValue="FALSE"/>
  </UserConfigurations>
  <Scene backgroundColor="#FF000000">
%s
  </Scene>
</WatchFace>
''' % (W, H, '\n'.join('      <ColorOption id="%s" displayName="theme_%s" colors="%s %s"/>' % (t[0], t[0], t[2], t[3]) for t in THEMES), scene())
open(os.path.join(HERE, 'app/res/raw/watchface.xml'), 'w').write(xml)

strings = {"app_name": "Velthon Watch", "theme_label": "Colour", "lang_label": "Language", "lang_en": "English", "lang_ar": "العربية",
           "verse_label": "Verse of the day", "coptic_label": "Coptic date"}
for t in THEMES: strings["theme_" + t[0]] = t[1]
open(os.path.join(HERE, 'app/res/values/strings.xml'), 'w').write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n%s\n</resources>\n'
    % '\n'.join('    <string name="%s">%s</string>' % (k, esc(v)) for k, v in strings.items()))
print("watchface.xml", len(xml) // 1024, "KB,", len(VERSES), "verses")
