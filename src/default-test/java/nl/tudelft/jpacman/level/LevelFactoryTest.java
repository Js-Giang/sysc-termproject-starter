package nl.tudelft.jpacman.level;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import nl.tudelft.jpacman.npc.ghost.GhostFactory;
import nl.tudelft.jpacman.points.PointCalculator;
import nl.tudelft.jpacman.sprite.PacManSprites;
import org.junit.jupiter.api.Test;

class LevelFactoryTest {

    @Test
    void createdPelletHasValueOfTwenty() {
        LevelFactory factory = new LevelFactory(
            mock(PacManSprites.class),
            mock(GhostFactory.class),
            mock(PointCalculator.class));

        assertThat(factory.createPellet().getValue()).isEqualTo(20);
    }
}
