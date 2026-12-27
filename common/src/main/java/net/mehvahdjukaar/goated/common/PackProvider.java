package net.mehvahdjukaar.goated.common;

import com.google.gson.JsonParser;
import net.mehvahdjukaar.goated.Goated;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.resources.RPUtils;
import net.mehvahdjukaar.moonlight.api.resources.ResType;
import net.mehvahdjukaar.moonlight.api.resources.pack.DynamicServerResourceProvider;
import net.mehvahdjukaar.moonlight.api.resources.pack.PackGenerationStrategy;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceGenTask;
import net.mehvahdjukaar.moonlight.api.resources.pack.ResourceSink;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

public class PackProvider extends DynamicServerResourceProvider {

    public PackProvider() {
        super(Goated.res("generated_pack"), PackGenerationStrategy.REGEN_ON_EVERY_RELOAD);
    }

    @Override
    protected Collection<String> gatherSupportedNamespaces() {
        return List.of("minecraft");
    }

    @Override
    public boolean canUseExternalResourcePacks() {
        return true;
    }

    @Override
    protected void regenerateDynamicAssets(Consumer<ResourceGenTask> executor) {
        executor.accept(PackProvider::addChevonToGoat);
    }

    private static void addChevonToGoat(ResourceManager manager, ResourceSink sink) {
        if (Goated.HAS_OTHER_CHEVON) return;

        Identifier res = Identifier.withDefaultNamespace("entities/goat");

        var json = JsonParser.parseString("""
                {
                  "type": "minecraft:entity",
                  "pools": [
                    {
                      "bonus_rolls": 0.0,
                      "entries": [
                        {
                          "type": "minecraft:item",
                          "functions": [
                            {
                              "add": false,
                              "count": {
                                "type": "minecraft:uniform",
                                "max": 3.0,
                                "min": 1.0
                              },
                              "function": "minecraft:set_count"
                            },
                            {
                              "conditions": [
                                {
                                  "condition": "minecraft:any_of",
                                  "terms": [
                                    {
                                      "condition": "minecraft:entity_properties",
                                      "entity": "this",
                                      "predicate": {
                                        "flags": {
                                          "is_on_fire": true
                                        }
                                      }
                                    },
                                    {
                                      "condition": "minecraft:entity_properties",
                                      "entity": "direct_attacker",
                                      "predicate": {
                                        "equipment": {
                                          "mainhand": {
                                            "predicates": {
                                              "minecraft:enchantments": [
                                                {
                                                  "enchantments": "#minecraft:smelts_loot"
                                                }
                                              ]
                                            }
                                          }
                                        }
                                      }
                                    }
                                  ]
                                }
                              ],
                              "function": "minecraft:furnace_smelt"
                            },
                            {
                              "count": {
                                "type": "minecraft:uniform",
                                "max": 1.0,
                                "min": 0.0
                              },
                              "enchantment": "minecraft:looting",
                              "function": "minecraft:enchanted_count_increase"
                            }
                          ],
                          "name": "goated:chevon"
                        }
                      ],
                      "rolls": 1.0
                    }
                  ],
                  "random_sequence": "minecraft:entities/goat"
                }
                """);

        var o = manager.getResource(ResType.LOOT_TABLES.getPath(res));
        try (var r = o.orElseThrow().open()) {
            var j = RPUtils.deserializeJson(r);
            if (j.has("pools")) return;
        } catch (Exception ignored) {
            if (PlatHelper.isDev()) throw new AssertionError();
            return;
        }
        sink.addJson(res, json, ResType.LOOT_TABLES);
    }

}
