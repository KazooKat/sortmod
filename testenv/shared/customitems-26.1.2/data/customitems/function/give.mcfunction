# Custom Item Highlighter — test items
# Run with: /function customitems:give
# Mirrors the real Luma MC item style: enchantments at top, description in
# the middle, two "·•✦ ★ ✦•·" decorative lines flanking the tier line at the
# bottom. The tier line is the SECOND-TO-LAST lore entry, which is what
# LoreColorExtractor scans for distinct non-white colors.

clear @s

# === Item 1: Hell Striders — full rainbow tier (11 colors), the real Luma reference ===
give @s netherite_boots[custom_name={text:"Hell Striders",color:"gold",italic:false,bold:true},custom_data={lumamc:1b},lore=[{text:"Protection IV",color:"gray",italic:false},{text:"Fire Protection IX",color:"gray",italic:false},{text:"Soul Speed III",color:"gray",italic:false},{text:"Unbreaking X",color:"gray",italic:false},{text:"Mending",color:"gray",italic:false},{text:"Lava Walker I",color:"gold",italic:false},{text:"",italic:false},{text:"Allows the wearer to walk on lava.",color:"white",italic:false},{text:"",italic:false},{text:"·•✦ ★ ✦•·",color:"yellow",italic:false},{text:"Tier · ",color:"gray",italic:false,extra:[{text:"L",color:"#9966FF",bold:true},{text:"u",color:"#FF3366",bold:true},{text:"m",color:"#FF6633",bold:true},{text:"a",color:"#FFCC33",bold:true},{text:"l",color:"#FFFF33",bold:true},{text:"y",color:"#99FF33",bold:true},{text:"m",color:"#33FF66",bold:true},{text:"p",color:"#33FFCC",bold:true},{text:"i",color:"#33CCFF",bold:true},{text:"c",color:"#3366FF",bold:true},{text:"s",color:"#9933FF",bold:true},{text:" 2025",color:"#33CC33",bold:true}]},{text:"·•✦ ★ ✦•·",color:"yellow",italic:false}]]

# === Item 2: Lumalympics Sword — same rainbow tier on a 2D sprite ===
give @s diamond_sword[custom_name={text:"Lumalympics Sword",color:"gold",italic:false},custom_data={lumamc:1b},lore=[{text:"Sharpness V",color:"gray",italic:false},{text:"Fire Aspect II",color:"gray",italic:false},{text:"Unbreaking III",color:"gray",italic:false},{text:"",italic:false},{text:"·•✦ ★ ✦•·",color:"yellow",italic:false},{text:"Tier · ",color:"gray",italic:false,extra:[{text:"L",color:"#9966FF",bold:true},{text:"u",color:"#FF3366",bold:true},{text:"m",color:"#FF6633",bold:true},{text:"a",color:"#FFCC33",bold:true},{text:"l",color:"#FFFF33",bold:true},{text:"y",color:"#99FF33",bold:true},{text:"m",color:"#33FF66",bold:true},{text:"p",color:"#33FFCC",bold:true},{text:"i",color:"#33CCFF",bold:true},{text:"c",color:"#3366FF",bold:true},{text:"s",color:"#9933FF",bold:true},{text:" 2025",color:"#33CC33",bold:true}]},{text:"·•✦ ★ ✦•·",color:"yellow",italic:false}]]

# === Item 3: 3-color tier (cycle test, simpler) ===
give @s iron_pickaxe[custom_name={text:"Trio Pickaxe",color:"aqua",italic:false},custom_data={lumamc:1b},lore=[{text:"Cycles red, yellow, green",color:"gray",italic:false},{text:"·•✦ ★ ✦•·",color:"yellow",italic:false},{text:"Tier · ",color:"gray",italic:false,extra:[{text:"S",color:"red",bold:true},{text:"S",color:"yellow",bold:true},{text:"S",color:"green",bold:true}]},{text:"·•✦ ★ ✦•·",color:"yellow",italic:false}]]

# === Item 4: 2-color tier (alternation test) ===
give @s shield[custom_name={text:"Duo Shield",color:"blue",italic:false},custom_data={lumamc:1b},lore=[{text:"Alternates blue and purple",color:"gray",italic:false},{text:"·•✦ ★ ✦•·",color:"yellow",italic:false},{text:"Tier · ",color:"gray",italic:false,extra:[{text:"A",color:"blue",bold:true},{text:"A",color:"light_purple",bold:true}]},{text:"·•✦ ★ ✦•·",color:"yellow",italic:false}]]

# === Item 5: single-color tier (static test, no cycling) ===
give @s diamond_chestplate[custom_name={text:"Solo Chestplate",color:"green",italic:false},custom_data={lumamc:1b},lore=[{text:"Single static magenta",color:"gray",italic:false},{text:"·•✦ ★ ✦•·",color:"yellow",italic:false},{text:"Tier · ",color:"gray",italic:false,extra:[{text:"B",color:"#FF55FF",bold:true}]},{text:"·•✦ ★ ✦•·",color:"yellow",italic:false}]]

# === Item 6: custom_data only — no name, no lore (highlightColor fallback) ===
give @s cookie[custom_data={lumamc:1b}] 16

# === Item 7: custom_name only, no lore (highlightColor fallback via name color) ===
give @s apple[custom_name={text:"Plain Custom Apple",color:"yellow",italic:false}] 8

# === Item 8: 3D-model block with custom data (block-silhouette check) ===
give @s diamond_block[custom_data={lumamc:1b}] 4

# === Item 9: vanilla negative control — must NOT be highlighted ===
give @s stick 32

tellraw @s {"text":"[CustomItemHighlighter] Inventory populated with Luma-style test items.","color":"green"}
