
package nl.tudelft.jpacman.npc.ghost;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import nl.tudelft.jpacman.board.BoardFactory;
import nl.tudelft.jpacman.board.Direction;
import nl.tudelft.jpacman.level.Level;
import nl.tudelft.jpacman.level.LevelFactory;
import nl.tudelft.jpacman.level.MapParser;
import nl.tudelft.jpacman.level.Player;
import nl.tudelft.jpacman.level.PlayerFactory;
import nl.tudelft.jpacman.points.DefaultPointCalculator;
import nl.tudelft.jpacman.sprite.PacManSprites;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClydeTest {

    private Clyde setupClyde(int distance) {

        PacManSprites sprites = new PacManSprites();
        GhostFactory ghostFactory = new GhostFactory(sprites);

        LevelFactory levelFactory = new LevelFactory(
            sprites, ghostFactory, new DefaultPointCalculator()
        );

        MapParser parser = new MapParser(
            levelFactory, new BoardFactory(sprites)
        );

        Level level = parser.parseMap(Arrays.asList(
            "###############",
            "#          P  #",
            "###############"
        ));

        Player player = new PlayerFactory(sprites).createPacMan();
        level.registerPlayer(player);

        Clyde clyde = (Clyde) ghostFactory.createClyde();
        clyde.occupy(level.getBoard().squareAt(11 - distance, 1));

        // Confirm the actual shortest-path distance
        List<Direction> path = Navigation.shortestPath(
            clyde.getSquare(), player.getSquare(), clyde
        );

        assertNotNull(path);
        assertEquals(distance, path.size());
        if (distance > 0) {
            assertEquals(Direction.EAST, path.get(0));
        }

        return clyde;
    }

    @Test
    void clydeOnPlayerHasNoMove() {
        Clyde clyde = setupClyde(0);

        assertEquals(Optional.empty(), clyde.nextAiMove());
    }

    @Test
    void clydeWithoutPlayerHasNoMove() {
        PacManSprites sprites = new PacManSprites();
        GhostFactory ghostFactory = new GhostFactory(sprites);

        LevelFactory levelFactory = new LevelFactory(
            sprites, ghostFactory, new DefaultPointCalculator()
        );
        MapParser parser = new MapParser(
            levelFactory, new BoardFactory(sprites)
        );

        Level level = parser.parseMap(Arrays.asList(
            "#####",
            "#   #",
            "#####"
        ));

        Clyde clyde = (Clyde) ghostFactory.createClyde();
        clyde.occupy(level.getBoard().squareAt(1, 1));

        assertEquals(Optional.empty(), clyde.nextAiMove());
    }

    @Test
    void clydeCannotReachPlayerHasNoMove() {
        PacManSprites sprites = new PacManSprites();
        GhostFactory ghostFactory = new GhostFactory(sprites);

        LevelFactory levelFactory = new LevelFactory(
            sprites, ghostFactory, new DefaultPointCalculator()
        );
        MapParser parser = new MapParser(
            levelFactory, new BoardFactory(sprites)
        );

        Level level = parser.parseMap(Arrays.asList(
            "#####",
            "#P# #",
            "#####"
        ));
        Player player = new PlayerFactory(sprites).createPacMan();
        level.registerPlayer(player);

        Clyde clyde = (Clyde) ghostFactory.createClyde();
        clyde.occupy(level.getBoard().squareAt(3, 1));

        assertNull(Navigation.shortestPath(
            clyde.getSquare(), player.getSquare(), clyde
        ));
        assertEquals(Optional.empty(), clyde.nextAiMove());
    }

    // Interior point: distance 7
    @Test
    void clydeWithinShyDistanceMovesAwayFromPlayer() {
        Clyde clyde = setupClyde(7);

        assertEquals(
            Optional.of(Direction.WEST),
            clyde.nextAiMove()
        );
    }

    // On-point: distance 8
    @Test
    void clydeAtShyDistanceUsesBoundaryBehaviour() {
        Clyde clyde = setupClyde(8);

        assertEquals(
            Optional.of(Direction.WEST),
            clyde.nextAiMove()
        );
    }

    // Off-point: distance 9
    @Test
    void clydeBeyondShyDistanceChasesPlayer() {
        Clyde clyde = setupClyde(9);

        assertEquals(
            Optional.of(Direction.EAST),
            clyde.nextAiMove()
        );
    }
}
