package com.einsteinmods.cheatsheet.gametest;

import com.einsteinmods.cheatsheet.core.commands.BuiltInCommand;
import com.einsteinmods.cheatsheet.core.commands.BuiltInCommands;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.ParseContext;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Every line of every built-in command and combo of the cheat sheet ({@link BuiltInCommands})
 * parses with the game's own command parser, as an operator (permission level 4) standing in the
 * test structure: no syntax error, nothing left unread, and it ends on a command that runs. Parsing
 * resolves what the parser checks (game rule names, items and their components, block states,
 * inline predicates, text components); summon data and structure ids are only checked when a
 * command runs.
 */
public final class BuiltInCommandsGameTest {
  @GameTest
  public void everyBuiltInCommandParses(GameTestHelper helper) {
    ParseBox parser = helper.getLevel().getServer().getCommands().parseBox();
    CommandSourceStack source =
        helper
            .getLevel()
            .getServer()
            .createCommandSourceStack()
            .withLevel(helper.getLevel())
            .withPosition(Vec3.atBottomCenterOf(helper.absolutePos(BlockPos.ZERO)))
            .withPermission(LevelBasedPermissionSet.OWNER)
            .withSuppressedOutput();
    ParseContext context = ParseContext.of(source);
    List<String> failures = new ArrayList<>();
    for (BuiltInCommand command : BuiltInCommands.ALL) {
      for (String line : command.lines()) {
        String problem = problem(parser.parse(line, context));
        if (problem != null) {
          failures.add(command.key() + " (" + line + "): " + problem);
        }
      }
    }
    helper.assertTrue(
        failures.isEmpty(),
        "built-in commands that no longer parse:\n" + String.join("\n", failures));
    helper.succeed();
  }

  /**
   * What is wrong with the parse, as vanilla's own check before running a command sees it ({@code
   * Commands#finishParsing}: a syntax error, input left unread, or no command at the end), or null
   * when it is valid.
   */
  private static @Nullable String problem(ParseBox.Result parse) {
    try {
      parse.unpack();
      return null;
    } catch (CommandSyntaxException exception) {
      return exception.getMessage();
    }
  }
}
