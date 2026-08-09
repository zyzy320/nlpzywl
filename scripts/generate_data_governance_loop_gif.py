from pathlib import Path
from math import sin

from PIL import Image, ImageDraw, ImageFont


WIDTH, HEIGHT = 1680, 780
SCALE = 2
FRAME_COUNT = 54
START_HOLD_FRAMES = 10
END_HOLD_FRAMES = 8
OUTPUT = Path(__file__).resolve().parents[1] / "Job-ui" / "src" / "assets" / "images" / "data-governance-loop.gif"


def font(size, bold=False):
    candidates = [
        Path("C:/Windows/Fonts/msyhbd.ttc" if bold else "C:/Windows/Fonts/msyh.ttc"),
        Path("C:/Windows/Fonts/simhei.ttf"),
    ]
    for candidate in candidates:
        if candidate.exists():
            return ImageFont.truetype(str(candidate), size * SCALE)
    return ImageFont.load_default()


FONT_LABEL = font(15, True)
FONT_NODE = font(20, True)
FONT_META = font(15)
FONT_SMALL = font(13, True)

START = (840, 104)
BRANCHES = {
    "news": (260, 265),
    "recruitment": (840, 265),
    "official": (1420, 265),
}
MERGE = (840, 450)
CHAIN = {
    "clean": (220, 630),
    "standard": (540, 630),
    "score": (860, 630),
    "database": (1180, 630),
    "publish": (1500, 630),
}

BRANCH_CARDS = {
    "news": ("01", "新闻关键词采集", "新闻 / 政策文本", "提取关键词，形成趋势信号", "#16a34a"),
    "recruitment": ("02", "招聘网站爬取", "岗位列表 / 岗位详情", "爬取岗位原文，保留链接", "#2563eb"),
    "official": ("03", "企业官网爬取", "企业社会招聘页", "采集官网岗位原始页面", "#0f766e"),
}
PROCESS_CARDS = {
    "clean": ("05", "清洗解析", "去空、去重、字段抽取", "规范薪资 / 地点 / 标签", "#0ea5b7"),
    "standard": ("06", "结构化岗位", "统一岗位结构与状态", "生成标准岗位数据", "#0891b2"),
    "score": ("07", "趋势与质量评分", "趋势关键词 + 岗位标签", "计算新兴度 / 数据质量", "#7c3aed"),
    "database": ("08", "写入岗位库", "写入 job_position", "沉淀可审核岗位", "#ea580c"),
    "publish": ("09", "审核发布", "管理员审核岗位", "通过后发布到前台", "#d97706"),
}


def s(value):
    return int(round(value * SCALE))


def text(draw, xy, value, fill, font_obj, anchor=None):
    draw.text((s(xy[0]), s(xy[1])), value, fill=fill, font=font_obj, anchor=anchor)


def rounded(draw, box, radius, fill, outline=None, width=1):
    draw.rounded_rectangle(tuple(s(v) for v in box), radius=s(radius), fill=fill, outline=outline, width=s(width))


def line(draw, start, end, color, width=4, dashed=False):
    x1, y1 = start
    x2, y2 = end
    if dashed:
        pieces = 18
        for index in range(pieces):
            if index % 2 == 0:
                xa = x1 + (x2 - x1) * index / pieces
                xb = x1 + (x2 - x1) * (index + 1) / pieces
                ya = y1 + (y2 - y1) * index / pieces
                yb = y1 + (y2 - y1) * (index + 1) / pieces
                draw.line((s(xa), s(ya), s(xb), s(yb)), fill=color, width=s(width))
    else:
        draw.line((s(x1), s(y1), s(x2), s(y2)), fill=color, width=s(width))


def arrow(draw, start, end, color, width=4, dashed=False):
    line(draw, start, end, color, width, dashed)
    x1, y1 = start
    x2, y2 = end
    if abs(x2 - x1) >= abs(y2 - y1):
        direction = 1 if x2 > x1 else -1
        points = [(x2, y2), (x2 - direction * 12, y2 - 8), (x2 - direction * 12, y2 + 8)]
    else:
        direction = 1 if y2 > y1 else -1
        points = [(x2, y2), (x2 - 8, y2 - direction * 12), (x2 + 8, y2 - direction * 12)]
    draw.polygon([(s(x), s(y)) for x, y in points], fill=color)


def elbow_arrow(draw, points, color, width=4, dashed=False):
    for start, end in zip(points, points[1:]):
        line(draw, start, end, color, width, dashed)
    arrow(draw, points[-2], points[-1], color, width, dashed)


def point_on_polyline(points, progress):
    segments = []
    total = 0
    for start, end in zip(points, points[1:]):
        length = ((end[0] - start[0]) ** 2 + (end[1] - start[1]) ** 2) ** 0.5
        segments.append((start, end, length))
        total += length
    target = total * max(0, min(1, progress))
    walked = 0
    for start, end, length in segments:
        if walked + length >= target:
            ratio = 0 if length == 0 else (target - walked) / length
            return (start[0] + (end[0] - start[0]) * ratio, start[1] + (end[1] - start[1]) * ratio)
        walked += length
    return points[-1]


def draw_marker(draw, position, color="#0ea5b7"):
    x, y = position
    pulse = 12 + int(3 * (sin((x + y) / 40) + 1) / 2)
    draw.ellipse((s(x - pulse), s(y - pulse), s(x + pulse), s(y + pulse)), fill="#cffafe")
    draw.ellipse((s(x - 7), s(y - 7), s(x + 7), s(y + 7)), fill=color)
    draw.ellipse((s(x - 2.5), s(y - 2.5), s(x + 2.5), s(y + 2.5)), fill="#ffffff")


def draw_card(draw, center, card, active=False, width=310, height=112):
    cx, cy = center
    left, top, right, bottom = cx - width / 2, cy - height / 2, cx + width / 2, cy + height / 2
    code, title, source, detail, accent = card
    if active:
        rounded(draw, (left - 6, top - 6, right + 6, bottom + 6), 14, "#dffafe")
    rounded(draw, (left, top, right, bottom), 12, "#ffffff", accent if active else "#d7e6ee", 3 if active else 1)
    rounded(draw, (left + 16, top + 15, left + 58, top + 43), 8, accent if active else "#e8f4f7")
    text(draw, (left + 37, top + 29), code, "#ffffff" if active else "#0e7490", FONT_SMALL, "mm")
    text(draw, (left + 74, top + 15), title, "#0f172a", FONT_NODE)
    text(draw, (left + 18, top + 63), source, accent if active else "#475569", FONT_META)
    text(draw, (left + 18, top + 88), detail, "#64748b", FONT_META)


def draw_merge_note(draw):
    rounded(draw, (562, 352, 1118, 384), 16, "#f8fbfe", "#d7edf2")
    text(
        draw,
        (840, 368),
        "三路数据在原始库汇合，保留来源、原文和采集状态",
        "#64748b",
        FONT_SMALL,
        "mm",
    )


def make_frame(frame_index):
    image = Image.new("RGB", (WIDTH * SCALE, HEIGHT * SCALE), "#f8fbfe")
    draw = ImageDraw.Draw(image)

    rounded(draw, (24, 22, 1656, 750), 18, "#f8fbfe", "#d7edf2")
    text(draw, (58, 52), "DATA LINEAGE · LIVE FLOW", "#0e7490", FONT_LABEL)
    text(draw, (1620, 52), "趋势信号 + 岗位供给 → 治理入库 → 审核发布", "#0f766e", FONT_LABEL, "ra")

    source_color = "#acdce4"
    main_color = "#10a8c2"
    phase = frame_index / (FRAME_COUNT - 1) * 7

    start_bottom = (START[0], START[1] + 56)
    branch_paths = {
        key: [start_bottom, (START[0], 180), (center[0], 180), (center[0], center[1] - 56)]
        for key, center in BRANCHES.items()
    }
    merge_paths = {
        key: [(center[0], center[1] + 56), (center[0], 350), (MERGE[0], 350), (MERGE[0], MERGE[1] - 56)]
        for key, center in BRANCHES.items()
    }
    merge_to_clean = [(MERGE[0], MERGE[1] + 56), (MERGE[0], 535), (CHAIN["clean"][0], 535), (CHAIN["clean"][0], CHAIN["clean"][1] - 58)]
    chain_paths = [
        [(CHAIN["clean"][0] + 142, CHAIN["clean"][1]), (CHAIN["standard"][0] - 142, CHAIN["standard"][1])],
        [(CHAIN["standard"][0] + 142, CHAIN["standard"][1]), (CHAIN["score"][0] - 142, CHAIN["score"][1])],
        [(CHAIN["score"][0] + 142, CHAIN["score"][1]), (CHAIN["database"][0] - 142, CHAIN["database"][1])],
        [(CHAIN["database"][0] + 142, CHAIN["database"][1]), (CHAIN["publish"][0] - 142, CHAIN["publish"][1])],
    ]

    for path in branch_paths.values():
        elbow_arrow(draw, path, source_color)
    for path in merge_paths.values():
        elbow_arrow(draw, path, source_color)
    elbow_arrow(draw, merge_to_clean, source_color)
    for path in chain_paths:
        arrow(draw, path[0], path[1], source_color)

    if phase < 1:
        ratio = phase
        for key, path in branch_paths.items():
            elbow_arrow(draw, path, main_color)
            draw_marker(draw, point_on_polyline(path, ratio), BRANCH_CARDS[key][4])
    elif phase < 2:
        ratio = phase - 1
        for key, path in merge_paths.items():
            elbow_arrow(draw, path, main_color)
            draw_marker(draw, point_on_polyline(path, ratio), BRANCH_CARDS[key][4])
    elif phase < 3:
        ratio = phase - 2
        elbow_arrow(draw, merge_to_clean, main_color)
        draw_marker(draw, point_on_polyline(merge_to_clean, ratio))
    else:
        step = min(3, int(phase - 3))
        ratio = phase - 3 - step
        path = chain_paths[step]
        arrow(draw, path[0], path[1], main_color)
        draw_marker(draw, point_on_polyline(path, ratio), PROCESS_CARDS[list(CHAIN.keys())[step + 1]][4])

    draw_card(draw, START, ("00", "采集任务", "新闻关键词 + 岗位采集任务", "统一调度多源采集", "#0ea5b7"), phase < 0.35, 350)
    for key, center in BRANCHES.items():
        draw_card(draw, center, BRANCH_CARDS[key], phase < 2, 330)
    draw_card(draw, MERGE, ("04", "原始数据入库", "原始 JSON / HTML / 页面片段", "落库并保留来源链路", "#0f766e"), 1.65 <= phase < 3, 390)
    for key, center in CHAIN.items():
        index = list(CHAIN.keys()).index(key)
        active = 2.65 + index <= phase < 3.9 + index or (key == "publish" and phase >= 5.65)
        draw_card(draw, center, PROCESS_CARDS[key], active, 284, 116)

    text(draw, (178, 180), "趋势信号", "#16a34a", FONT_SMALL)
    text(draw, (1375, 180), "岗位供给", "#2563eb", FONT_SMALL)
    draw_merge_note(draw)
    return image.resize((WIDTH, HEIGHT), Image.Resampling.LANCZOS)


def main():
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    frames = [
        make_frame(index).quantize(colors=256, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
        for index in range(FRAME_COUNT)
    ]
    frames = [frames[0].copy() for _ in range(START_HOLD_FRAMES)] + frames + [frames[-1].copy() for _ in range(END_HOLD_FRAMES)]
    frames[0].save(OUTPUT, save_all=True, append_images=frames[1:], duration=135, loop=0, optimize=True, disposal=2)
    print(f"generated {OUTPUT} ({OUTPUT.stat().st_size} bytes, {len(frames)} frames)")


if __name__ == "__main__":
    main()
