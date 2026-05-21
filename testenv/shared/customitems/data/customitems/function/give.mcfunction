# Custom Item Highlighter — test items
# Run with: /function customitems:give

clear @s

# Item 1: custom name + tier line with 3 colored letters (cycle test)
give @s diamond_sword[minecraft:custom_name='{"text":"Triple-Tier Sword","color":"gold","italic":false}',minecraft:custom_data={lumamc:1b},minecraft:lore=['{"text":"Cycles through red, yellow, green","color":"gray","italic":false}','{"text":"Tier ","color":"gray","italic":false,"extra":[{"text":"S","color":"red","bold":true},{"text":"S","color":"yellow","bold":true},{"text":"S","color":"green","bold":true}]}','{"text":"Bottom line (ignored)","color":"dark_gray","italic":false}']]

# Item 2: tier line with 2 colored letters (alternation test)
give @s iron_pickaxe[minecraft:custom_name='{"text":"Dual-Tier Pickaxe","color":"aqua","italic":false}',minecraft:lore=['{"text":"Alternates blue and purple","color":"gray","italic":false}','{"text":"Tier ","color":"gray","italic":false,"extra":[{"text":"A","color":"blue","bold":true},{"text":"A","color":"light_purple","bold":true}]}','{"text":"Bottom line (ignored)","color":"dark_gray","italic":false}']]

# Item 3: single tier color (static test)
give @s diamond_chestplate[minecraft:custom_name='{"text":"Single-Tier Armor","color":"green","italic":false}',minecraft:lore=['{"text":"Single static magenta","color":"gray","italic":false}','{"text":"Tier ","color":"gray","italic":false,"extra":[{"text":"B","color":"#FF55FF","bold":true}]}','{"text":"Bottom line (ignored)","color":"dark_gray","italic":false}']]

# Item 4: custom_data only — exercises detectByCustomData
give @s cookie[minecraft:custom_data={lumamc:1b}] 16

# Item 5: custom_name only, no lore — exercises highlightColor fallback
give @s apple[minecraft:custom_name='{"text":"Plain Custom Apple","color":"yellow","italic":false}'] 8

# Item 6: 3D block item (custom data) — visual outline check for blocks
give @s diamond_block[minecraft:custom_data={lumamc:1b}] 4

# Item 7: vanilla item (negative control — should NOT be highlighted)
give @s stick 32

tellraw @s {"text":"[CustomItemHighlighter] Inventory populated. Open inventory (E), hotbar, Inventory HUD+, and use Tweakeroo (default H) to inspect.","color":"green"}
