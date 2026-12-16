#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
远程唤醒（WakeOnLan）10 套启动器图标生成脚本。

设计约束：暖纸白 / 墨黑 / 暖灰，至多一抹朱红 #C00000 作状态点；不用绿、不用渐变。
产物：
  design/icons/svg/icon-XX.svg      源文件
  design/icons/html/icon-XX.html    512×512 渲染页（供 Chrome headless 截图）
  design/icons/icons-preview.html   离线预览页（另复制到交付目录）
图标 PNG（512×512）由 build_icons.sh 调用 Chrome headless 截图生成。
"""
import math
import os

HERE = os.path.dirname(os.path.abspath(__file__))

INK = "#141413"
PAPER = "#F2F1ED"
PAPER_WHITE = "#F5F2EA"
CHARCOAL = "#1A1A18"
GRAY = "#9C978D"
RED = "#C00000"


def pt(cx, cy, r, deg):
    a = math.radians(deg)
    return cx + r * math.cos(a), cy + r * math.sin(a)


def arc(cx, cy, r, a0, a1):
    """y 轴向下的屏幕坐标系：角度增大即顺时针。"""
    x0, y0 = pt(cx, cy, r, a0)
    x1, y1 = pt(cx, cy, r, a1)
    delta = (a1 - a0) % 360
    large = 1 if delta > 180 else 0
    return f"M{x0:.1f},{y0:.1f} A{r},{r} 0 {large} 1 {x1:.1f},{y1:.1f}"


def wrap(bg, content):
    return (
        f'<svg xmlns="http://www.w3.org/2000/svg" width="512" height="512" viewBox="0 0 512 512">\n'
        f'  <rect x="0" y="0" width="512" height="512" rx="116" fill="{bg}"/>\n'
        f'{content}\n'
        f'</svg>'
    )


def icon_01():
    # 脉冲环：开口圆环 + 缺口处一颗朱红电源点（默认方案）
    return wrap(
        PAPER,
        f'  <path d="{arc(250, 256, 114, 16, 344)}" fill="none" stroke="{INK}" stroke-width="28" stroke-linecap="round"/>\n'
        f'  <circle cx="364" cy="256" r="26" fill="{RED}"/>',
    )


def icon_02():
    # 信号弧：原点 + 三道四分之一圆弧
    ox, oy = 166, 338
    parts = [f'  <circle cx="{ox}" cy="{oy}" r="22" fill="{PAPER_WHITE}"/>']
    for r in (82, 142, 202):
        parts.append(
            f'  <path d="{arc(ox, oy, r, -90, 0)}" fill="none" stroke="{PAPER_WHITE}" stroke-width="26" stroke-linecap="round"/>'
        )
    return wrap(CHARCOAL, "\n".join(parts))


def icon_03():
    # 负形电源：黑圆中挖出纸色的电源符号
    return wrap(
        PAPER,
        f'  <circle cx="256" cy="256" r="152" fill="{INK}"/>\n'
        f'  <path d="{arc(256, 258, 74, -55, 235)}" fill="none" stroke="{PAPER}" stroke-width="26" stroke-linecap="round"/>\n'
        f'  <path d="M256,140 L256,214" fill="none" stroke="{PAPER}" stroke-width="26" stroke-linecap="round"/>',
    )


def icon_04():
    # 方波：单脉冲 + 末端朱红点
    return wrap(
        CHARCOAL,
        f'  <path d="M92,310 H176 V202 H310 V310 H364" fill="none" stroke="{PAPER_WHITE}" stroke-width="26" stroke-linecap="round" stroke-linejoin="round"/>\n'
        f'  <circle cx="406" cy="310" r="18" fill="{RED}"/>',
    )


def icon_05():
    # 破晓：地平线 + 半轮太阳 + 五道光芒
    horizon = 324
    parts = [
        f'  <path d="M88,{horizon} H424" fill="none" stroke="{INK}" stroke-width="26" stroke-linecap="round"/>',
        f'  <path d="M190,{horizon} A66,66 0 0 1 322,{horizon} Z" fill="{INK}"/>',
    ]
    for ang in (-144, -117, -90, -63, -36):
        x1, y1 = pt(256, horizon, 98, ang)
        x2, y2 = pt(256, horizon, 142, ang)
        parts.append(
            f'  <path d="M{x1:.1f},{y1:.1f} L{x2:.1f},{y2:.1f}" fill="none" stroke="{INK}" stroke-width="24" stroke-linecap="round"/>'
        )
    return wrap(PAPER, "\n".join(parts))


def icon_06():
    # 开关：描边胶囊 + 推到 ON 一侧的实心滑块
    return wrap(
        CHARCOAL,
        f'  <rect x="106" y="190" width="300" height="132" rx="66" fill="none" stroke="{PAPER_WHITE}" stroke-width="26"/>\n'
        f'  <circle cx="340" cy="256" r="42" fill="{PAPER_WHITE}"/>',
    )


def icon_07():
    # 折叠箭头：沿中轴折成两半的向上箭头，左黑右灰
    return wrap(
        PAPER,
        f'  <path d="M256,120 L118,286 H218 V412 H256 Z" fill="{INK}"/>\n'
        f'  <path d="M256,120 L394,286 H294 V412 H256 Z" fill="{GRAY}"/>',
    )


def icon_08():
    # 极简 W
    return wrap(
        CHARCOAL,
        f'  <path d="M108,142 L186,372 L256,200 L326,372 L404,142" fill="none" stroke="{PAPER_WHITE}" stroke-width="34" stroke-linecap="round" stroke-linejoin="round"/>',
    )


def icon_09():
    # 刻度环：圆环 + 十二道刻线（顶部一道为朱红）+ 中心点
    parts = [f'  <circle cx="256" cy="256" r="108" fill="none" stroke="{INK}" stroke-width="22"/>']
    for k in range(12):
        ang = k * 30 - 90
        if k == 0:
            x1, y1 = pt(256, 256, 140, ang)
            x2, y2 = pt(256, 256, 186, ang)
            parts.append(
                f'  <path d="M{x1:.1f},{y1:.1f} L{x2:.1f},{y2:.1f}" fill="none" stroke="{RED}" stroke-width="18" stroke-linecap="round"/>'
            )
        else:
            x1, y1 = pt(256, 256, 146, ang)
            x2, y2 = pt(256, 256, 176, ang)
            parts.append(
                f'  <path d="M{x1:.1f},{y1:.1f} L{x2:.1f},{y2:.1f}" fill="none" stroke="{INK}" stroke-width="16" stroke-linecap="round"/>'
            )
    parts.append(f'  <circle cx="256" cy="256" r="22" fill="{INK}"/>')
    return wrap(PAPER, "\n".join(parts))


def icon_10():
    # 魔术包矩阵：6 枚方块（0xFF 同步头）+ 4×4 十六个圆点（16 次 MAC 重复）
    parts = []
    for i in range(6):
        x = 101 + i * 54
        parts.append(f'  <rect x="{x}" y="110" width="40" height="40" rx="6" fill="{PAPER_WHITE}"/>')
    for row in range(4):
        for col in range(4):
            cx = 175 + col * 54
            cy = 220 + row * 54
            is_last = row == 3 and col == 3
            color = RED if is_last else PAPER_WHITE
            radius = 15 if is_last else 13
            parts.append(f'  <circle cx="{cx}" cy="{cy}" r="{radius}" fill="{color}"/>')
    return wrap(CHARCOAL, "\n".join(parts))


ITEMS = [
    ("01", "脉冲环", "Pulse Ring", icon_01, "暖纸底上的墨色开口圆环，缺口处一点朱红像被点亮的电源灯；最克制，也最耐看。", True),
    ("02", "信号弧", "Signal Arcs", icon_02, "从一枚原点向右上方扩散的三道信号弧，把「远程把唤醒信号送进内网」画成一个动作。", False),
    ("03", "负形电源", "Power Negative", icon_03, "实心黑圆里挖出电源符号的负形，用反白讲「开机」，任何尺寸下都一眼可辨。", False),
    ("04", "方波脉冲", "Square Pulse", icon_04, "一条方波从基线抬起又落回，末端收在一颗朱红点上——唤醒脉冲最直白的抽象。", False),
    ("05", "破晓", "Daybreak", icon_05, "地平线、半轮太阳与五道短光芒：破晓即「叫醒」，十套里唯一带叙事温度的一套。", False),
    ("06", "开关", "Toggle On", icon_06, "描边胶囊开关，滑块推到 ON 一侧，借用每个人对系统开关的公共记忆。", False),
    ("07", "折叠箭头", "Fold Arrow", icon_07, "向上箭头沿中轴折成两半，左黑右灰形成折纸般的受光面，方向感最强。", False),
    ("08", "极简 W", "Mark W", icon_08, "四笔构成的几何 W，把 Wake 的首字母做成一个利落的记号，最像品牌字标。", False),
    ("09", "刻度环", "Dial Ring", icon_09, "圆环、十二道刻线与中心圆点，像一只拨到唤醒时刻的仪表，精密、冷静。", False),
    ("10", "魔术包矩阵", "Packet Matrix", icon_10, "上排六枚方块是 0xFF 同步头，下方 4×4 十六个圆点是 16 次 MAC 重复——整枚图标就是魔术包本身。", False),
]

RENDER_HTML = """<!doctype html>
<html lang="zh-CN"><head><meta charset="utf-8">
<style>
html,body{{margin:0;padding:0;width:512px;height:512px;background:transparent;overflow:hidden}}
svg{{display:block;width:512px;height:512px}}
</style></head><body>{svg}</body></html>
"""


def build_preview_html():
    cards = []
    for num, name, en, _fn, desc, is_default in ITEMS:
        badge = '<span class="badge">当前默认</span>' if is_default else ""
        card_cls = "card is-default" if is_default else "card"
        cards.append(
            f'''      <article class="{card_cls}">
        <div class="thumb"><img src="icons/icon-{num}.png" width="128" height="128" alt="图标方案 {num} {name}"></div>
        <div class="meta">
          <div class="line1"><span class="num">{num}</span><h2 class="name">{name}</h2><span class="en">{en}</span>{badge}</div>
          <p class="desc">{desc}</p>
        </div>
      </article>'''
        )
    cards_html = "\n".join(cards)
    return f'''<!doctype html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>远程唤醒 · 图标方案（10 选）</title>
<style>
  :root {{
    --paper: #F2F1ED;
    --card: #FCFBF8;
    --border: #DFDAD0;
    --ink: #171716;
    --muted: #74706A;
    --faint: #A29D94;
    --red: #C00000;
    --mono: "SFMono-Regular", "JetBrains Mono", Consolas, "Liberation Mono", Menlo, monospace;
    --sans: -apple-system, "PingFang SC", "HarmonyOS Sans SC", "Microsoft YaHei", "Noto Sans CJK SC", "Segoe UI", Roboto, sans-serif;
  }}
  * {{ box-sizing: border-box; }}
  html, body {{ margin: 0; padding: 0; background: var(--paper); color: var(--ink); }}
  body {{ font-family: var(--sans); -webkit-font-smoothing: antialiased; }}
  .page {{ max-width: 1120px; margin: 0 auto; padding: 46px 28px 56px; }}
  header {{ display: flex; align-items: flex-end; justify-content: space-between; gap: 24px; padding-bottom: 22px; border-bottom: 1px solid var(--border); }}
  .kicker {{ font-family: var(--mono); font-size: 11px; letter-spacing: 1.8px; color: var(--muted); margin: 0 0 12px; }}
  h1 {{ margin: 0; font-size: 30px; line-height: 1.22; font-weight: 650; letter-spacing: 1.5px; }}
  h1 small {{ display: block; margin-top: 6px; font-size: 12px; font-weight: 500; letter-spacing: 2px; color: var(--muted); font-family: var(--mono); }}
  .default-note {{ display: flex; align-items: center; gap: 10px; font-size: 13px; letter-spacing: 1.2px; color: var(--ink); white-space: nowrap; padding-bottom: 4px; }}
  .default-note i {{ width: 9px; height: 9px; border-radius: 50%; background: var(--red); display: inline-block; }}
  .default-note b {{ font-weight: 650; }}
  .grid {{ display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 16px; margin-top: 26px; }}
  .card {{ display: flex; gap: 18px; align-items: center; background: var(--card); border: 1px solid var(--border); border-radius: 16px; padding: 16px 18px 16px 16px; }}
  .card.is-default {{ border-color: var(--ink); }}
  .thumb {{ flex: 0 0 auto; width: 128px; height: 128px; border-radius: 28px; overflow: hidden; line-height: 0; }}
  .thumb img {{ display: block; width: 128px; height: 128px; }}
  .meta {{ min-width: 0; }}
  .line1 {{ display: flex; align-items: baseline; flex-wrap: wrap; gap: 8px; }}
  .num {{ font-family: var(--mono); font-size: 12px; letter-spacing: 1px; color: var(--muted); }}
  .name {{ margin: 0; font-size: 17px; font-weight: 650; letter-spacing: 1.2px; }}
  .en {{ font-family: var(--mono); font-size: 10.5px; letter-spacing: 1.2px; color: var(--faint); text-transform: uppercase; }}
  .badge {{ font-size: 10.5px; letter-spacing: 1.2px; color: var(--card); background: var(--ink); border-radius: 4px; padding: 3px 7px 2px; }}
  .desc {{ margin: 8px 2px 0 0; font-size: 12.5px; line-height: 1.72; color: var(--muted); letter-spacing: .2px; }}
  footer {{ margin-top: 30px; padding-top: 18px; border-top: 1px solid var(--border); font-size: 11.5px; line-height: 1.8; color: var(--faint); letter-spacing: .4px; }}
  footer b {{ color: var(--muted); font-weight: 600; }}
  @media (max-width: 760px) {{
    .page {{ padding: 28px 16px 36px; }}
    header {{ flex-direction: column; align-items: flex-start; }}
    .grid {{ grid-template-columns: 1fr; }}
    h1 {{ font-size: 24px; }}
  }}
</style>
</head>
<body>
<div class="page">
  <header>
    <div>
      <p class="kicker">WAKE-ON-LAN · ICON SYSTEM / 10 OPTIONS</p>
      <h1>远程唤醒 · 图标方案<small>暖纸白 / 墨黑 / 暖灰 · 一抹朱红 #C00000 只做状态点</small></h1>
    </div>
    <div class="default-note"><i></i>当前默认：<b>01 脉冲环</b></div>
  </header>
  <main class="grid">
{cards_html}
  </main>
  <footer>
    10 套方案共用同一套视觉语言：暖纸白 <b>#F2F1ED</b>、墨黑 <b>#141413</b>、暖灰 <b>#9C978D</b>，仅在 01 / 04 / 09 / 10 中以极少量朱红 <b>#C00000</b> 作状态点；不含绿色与渐变。<br>
    每枚图标为 512×512 PNG（圆角 116px），默认方案 01 已做成 Android 自适应图标（前景矢量 + 暖纸底 + monochrome 层），可直接替换 <b>res/mipmap-anydpi-v26/ic_launcher.xml</b> 的前景资源切换方案。
  </footer>
</div>
</body>
</html>
'''


def main():
    svg_dir = os.path.join(HERE, "svg")
    html_dir = os.path.join(HERE, "html")
    os.makedirs(svg_dir, exist_ok=True)
    os.makedirs(html_dir, exist_ok=True)
    for num, name, en, fn, _desc, _default in ITEMS:
        svg = fn()
        with open(os.path.join(svg_dir, f"icon-{num}.svg"), "w", encoding="utf-8") as f:
            f.write(svg + "\n")
        with open(os.path.join(html_dir, f"icon-{num}.html"), "w", encoding="utf-8") as f:
            f.write(RENDER_HTML.format(svg=svg))
    preview = build_preview_html()
    with open(os.path.join(HERE, "icons-preview.html"), "w", encoding="utf-8") as f:
        f.write(preview)
    print("generated 10 svg + 10 html + preview")


if __name__ == "__main__":
    main()
