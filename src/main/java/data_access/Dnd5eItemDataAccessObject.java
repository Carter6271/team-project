package data_access;

import entity.Item;
import entity.ItemType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * Loads items for the dungeon from the D&D 5e API (https://www.dnd5eapi.co/).
 *
 * <p>Endpoints used:</p>
 * <ul>
 *   <li>GET /api/2014/equipment/{index}: ordinary weapons and armor, e.g. "longsword"</li>
 *   <li>GET /api/2014/magic-items/{index}: magic items, e.g. "dragon-slayer"</li>
 *   <li>GET /api/2014/equipment-categories/{category}: every weapon, armor or potion</li>
 * </ul>
 *
 * <p>Uses OkHttp and org.json, the same libraries as the team's Dnd5eCatalogGateway.
 * If the API can't be reached, getItem() returns null and DungeonFactory uses a
 * hard-coded item instead, so the game still works offline.</p>
 */
public class Dnd5eItemDataAccessObject implements ItemDataAccessInterface {
    /** Every request starts with this; the category and index go on the end. */
    private static final String BASE_URL = "https://www.dnd5eapi.co/api/2014/";
    /** Give up on a request after this many seconds, so the game doesn't hang. */
    private static final int TIMEOUT_SECONDS = 5;
    /** An unarmored character's Armor Class; armor's power is how much it adds to this. */
    private static final int UNARMORED_AC = 10;
    /** Reject API placeholder entries such as "Weapon 1" and "Armor 2". */
    private static final Pattern PLACEHOLDER_EQUIPMENT_NAME =
            Pattern.compile("^(weapon|armor)\\s*[-+]?\\s*\\d+$", Pattern.CASE_INSENSITIVE);

    // Power of a magic item, based on its rarity: rarer items are stronger.
    private static final int POWER_COMMON = 2;
    private static final int POWER_UNCOMMON = 4;
    private static final int POWER_RARE = 6;
    private static final int POWER_VERY_RARE = 8;
    private static final int POWER_LEGENDARY = 10;
    /** Used when the rarity is "Varies" or unknown. */
    private static final int POWER_DEFAULT = 3;

    /** The HTTP client, reused for every request. */
    private final OkHttpClient client;
    /** Items already loaded, so each one is only downloaded once. */
    private final Map<String, Item> cache = new HashMap<>();
    /** Category lists already loaded, e.g. "weapon" -> ["equipment/club", ...]. */
    private final Map<String, List<String>> listCache = new HashMap<>();
    /** Set after a network failure, so we don't wait for a timeout on every item. */
    private boolean offline;

    /** Creates the DAO with short timeouts. */
    public Dnd5eItemDataAccessObject() {
        this(new OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .callTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build());
    }

    /**
     * Creates the DAO with a given HTTP client (useful for tests).
     *
     * @param client the HTTP client to use
     */
    public Dnd5eItemDataAccessObject(OkHttpClient client) {
        this.client = client;
    }

    /**
     * Downloads one item from the API.
     *
     * @param category EQUIPMENT or MAGIC_ITEMS
     * @param index    the item's index, e.g. "chain-mail"
     * @return the item, or null if it couldn't be loaded
     */
    @Override
    public Item getItem(String category, String index) {
        String path = category + "/" + index;
        // Already loaded (or already failed)? Reuse the answer.
        if (cache.containsKey(path)) {
            return cache.get(path);
        }
        if (isPlaceholderEquipmentName(index.replace('-', ' '))) {
            cache.put(path, null);
            return null;
        }
        Item item = null;
        JSONObject json = fetchJson(path);
        if (json != null) {
            try {
                if (MAGIC_ITEMS.equals(category)) {
                    String variant = firstVariant(json);
                    if (variant != null) {
                        // A "parent" item like Potion of Giant Strength, whose text covers
                        // all its variants (Hill, Frost, ...). Use the first variant instead.
                        item = getItem(MAGIC_ITEMS, variant);
                    }
                    else {
                        item = parseMagicItem(json);
                    }
                }
                else {
                    item = parseEquipment(json);
                }
            }
            catch (JSONException e) {
                // The reply wasn't the JSON we expected; leave item as null.
                item = null;
            }
        }
        if (item != null && isPlaceholderEquipmentName(item.getName())) {
            item = null;
        }
        cache.put(path, item);
        return item;
    }

    /**
     * Lists every item in a category, using
     * GET /api/2014/equipment-categories/{category}. The reply looks like:
     * <pre>
     * {"equipment": [{"index": "club", "url": "/api/2014/equipment/club"},
     *                {"index": "flame-tongue", "url": "/api/2014/magic-items/flame-tongue"}]}
     * </pre>
     *
     * @param equipmentCategory "weapon", "armor" or "potion"
     * @return "category/index" strings, or an empty list if the API can't be reached
     */
    @Override
    public List<String> listItems(String equipmentCategory) {
        if (listCache.containsKey(equipmentCategory)) {
            return listCache.get(equipmentCategory);
        }
        List<String> paths = Collections.emptyList();
        JSONObject json = fetchJson("equipment-categories/" + equipmentCategory);
        if (json != null) {
            try {
                paths = parseCategoryList(json);
            }
            catch (JSONException e) {
                paths = Collections.emptyList();
            }
        }
        listCache.put(equipmentCategory, paths);
        return paths;
    }

    /**
     * Turns a category reply into "category/index" strings. Public and static so it
     * can be tested without the internet.
     *
     * @param json the API response for one equipment category
     * @return e.g. ["equipment/club", "magic-items/flame-tongue"]
     */
    public static List<String> parseCategoryList(JSONObject json) {
        List<String> paths = new ArrayList<>();
        JSONArray equipment = json.optJSONArray("equipment");
        if (equipment == null) {
            return paths;
        }
        String prefix = "/api/2014/";
        for (int i = 0; i < equipment.length(); i++) {
            JSONObject entry = equipment.optJSONObject(i);
            String url = entry == null ? "" : entry.optString("url", "");
            // "/api/2014/equipment/club" -> "equipment/club"
            if (url.startsWith(prefix)) {
                String path = url.substring(prefix.length());
                if (path.startsWith(EQUIPMENT + "/") || path.startsWith(MAGIC_ITEMS + "/")) {
                    String index = path.substring(path.indexOf('/') + 1);
                    if (!isPlaceholderEquipmentName(index.replace('-', ' '))) {
                        paths.add(path);
                    }
                }
            }
        }
        return paths;
    }

    private static boolean isPlaceholderEquipmentName(String name) {
        return name != null && PLACEHOLDER_EQUIPMENT_NAME.matcher(name.trim()).matches();
    }

    /**
     * Returns the index of a magic item's first variant, if it has any.
     *
     * @param json a magic item from the API
     * @return e.g. "potion-of-giant-strength-hill", or null if there are no variants
     */
    static String firstVariant(JSONObject json) {
        JSONArray variants = json.optJSONArray("variants");
        if (variants == null || variants.length() == 0) {
            return null;
        }
        JSONObject first = variants.optJSONObject(0);
        String index = first == null ? "" : first.optString("index", "");
        return index.isEmpty() ? null : index;
    }

    /**
     * Downloads one JSON object from the API.
     *
     * @param path e.g. "equipment/longsword"
     * @return the parsed JSON, or null if the request failed
     */
    private JSONObject fetchJson(String path) {
        // An earlier request found no internet; don't wait for another timeout.
        if (offline) {
            return null;
        }
        Request request = new Request.Builder()
                .url(BASE_URL + path)
                .header("Accept", "application/json")
                .build();
        try (Response response = client.newCall(request).execute()) {
            ResponseBody body = response.body();
            if (response.isSuccessful() && body != null) {
                return new JSONObject(body.string());
            }
            // Any other status (e.g. 404 for a misspelled index) counts as "not found".
            return null;
        }
        catch (IOException e) {
            // No connection: use the fallback items for the rest of this run.
            offline = true;
            return null;
        }
        catch (JSONException | IllegalArgumentException e) {
            // The reply wasn't JSON, or the path made a bad URL.
            return null;
        }
    }

    /**
     * Turns a magic item from the API into an Item. The parts of the JSON we use:
     * <pre>
     * {
     *   "name": "Dragon Slayer",
     *   "equipment_category": {"name": "Weapon"},
     *   "rarity": {"name": "Rare"},
     *   "desc": ["Weapon (any sword), rare", "You gain a +1 bonus...", "..."]
     * }
     * </pre>
     * Public and static so it can be tested without the internet.
     *
     * @param json the API response
     * @return the item
     */
    public static Item parseMagicItem(JSONObject json) {
        String name = json.getString("name");

        // "desc" is a list of paragraphs. The first one is usually a category line
        // like "Potion, common", so skip it when there's more text after it.
        StringBuilder description = new StringBuilder();
        JSONArray desc = json.optJSONArray("desc");
        if (desc != null) {
            int start = desc.length() > 1 ? 1 : 0;
            for (int i = start; i < desc.length(); i++) {
                if (description.length() > 0) {
                    description.append(' ');
                }
                description.append(desc.getString(i));
            }
        }

        String category = nameOf(json.optJSONObject("equipment_category"));
        String rarity = nameOf(json.optJSONObject("rarity"));
        return new Item(name, description.toString(), typeFor(category), powerForRarity(rarity));
    }

    /**
     * Turns ordinary equipment (a weapon or armor) from the API into an Item.
     * Basic equipment has no description text, so we build one from its stats.
     * <pre>
     * Weapon: {"name": "Longsword", "equipment_category": {"index": "weapon"},
     *          "weapon_category": "Martial", "weapon_range": "Melee",
     *          "damage": {"damage_dice": "1d8", "damage_type": {"name": "Slashing"}}}
     * Armor:  {"name": "Chain Mail", "equipment_category": {"index": "armor"},
     *          "armor_category": "Heavy", "armor_class": {"base": 16}}
     * </pre>
     *
     * @param json the API response
     * @return the item
     */
    public static Item parseEquipment(JSONObject json) {
        String name = json.getString("name");
        String category = nameOf(json.optJSONObject("equipment_category"));
        ItemType type = typeFor(category);

        if (type == ItemType.WEAPON) {
            JSONObject damage = json.optJSONObject("damage");
            String dice = damage == null ? "" : damage.optString("damage_dice", "");
            String damageType = damage == null ? "" : nameOf(damage.optJSONObject("damage_type"));
            String description = json.optString("weapon_category", "") + " "
                    + json.optString("weapon_range", "").toLowerCase() + " weapon. Damage: "
                    + dice + " " + damageType.toLowerCase() + ".";
            return new Item(name, description.trim(), ItemType.WEAPON, averageRoll(dice));
        }

        // Armor: its power is how much it adds to Armor Class.
        JSONObject armorClass = json.optJSONObject("armor_class");
        int base = armorClass == null ? 0 : armorClass.optInt("base", 0);
        String armorCategory = json.optString("armor_category", "");
        int power;
        String description;
        if ("Shield".equalsIgnoreCase(armorCategory)) {
            // A shield's "base" is already a bonus, e.g. +2.
            power = base;
            description = "A shield. +" + base + " to Armor Class.";
        }
        else {
            // Body armor sets your Armor Class, e.g. Chain Mail sets it to 16.
            power = Math.max(0, base - UNARMORED_AC);
            description = armorCategory + " armor. Sets your Armor Class to " + base + ".";
        }
        return new Item(name, description.trim(), ItemType.ARMOR, power);
    }

    /**
     * Reads the "name" of a small JSON object such as {"index": "weapon", "name": "Weapon"}.
     *
     * @param object the object, possibly null
     * @return its name, or "" if missing
     */
    private static String nameOf(JSONObject object) {
        return object == null ? "" : object.optString("name", "");
    }

    /**
     * Maps the API's equipment category to our three item types.
     *
     * @param category e.g. "Potion", "Weapon", "Armor", "Ring"
     * @return the matching ItemType
     */
    static ItemType typeFor(String category) {
        String lower = category.toLowerCase();
        if (lower.contains("potion")) {
            return ItemType.POTION;
        }
        if (lower.contains("weapon") || lower.contains("ammunition")) {
            return ItemType.WEAPON;
        }
        // Armor, rings, wondrous items etc. count as protective gear.
        return ItemType.ARMOR;
    }

    /**
     * Turns a magic item's rarity into a power value.
     *
     * @param rarity e.g. "Common", "Very Rare"
     * @return the item's power
     */
    static int powerForRarity(String rarity) {
        switch (rarity.toLowerCase()) {
            case "common":
                return POWER_COMMON;
            case "uncommon":
                return POWER_UNCOMMON;
            case "rare":
                return POWER_RARE;
            case "very rare":
                return POWER_VERY_RARE;
            case "legendary":
            case "artifact":
                return POWER_LEGENDARY;
            default:
                return POWER_DEFAULT;
        }
    }

    /**
     * The average result of a dice roll like "1d8" or "2d6+1", rounded up.
     * For example 1d8 averages 4.5, so this returns 5.
     *
     * @param dice D&D dice notation
     * @return the average roll, or 0 if the text isn't dice notation
     */
    static int averageRoll(String dice) {
        try {
            String[] plus = dice.replace(" ", "").split("\\+");
            String[] parts = plus[0].toLowerCase().split("d");
            int count = Integer.parseInt(parts[0]);
            int sides = Integer.parseInt(parts[1]);
            int bonus = plus.length > 1 ? Integer.parseInt(plus[1]) : 0;
            // The average of one die with N sides is (N + 1) / 2.
            return (int) Math.ceil(count * (sides + 1) / 2.0) + bonus;
        }
        catch (RuntimeException e) {
            return 0;
        }
    }
}
