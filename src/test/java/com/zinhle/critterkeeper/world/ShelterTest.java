package com.zinhle.critterkeeper.world;

import org.junit.jupiter.api.Test;
import com.zinhle.critterkeeper.creatures.PuppyCreature;
import com.zinhle.critterkeeper.creatures.RabbitCreature;
import com.zinhle.critterkeeper.hazards.MudPuddle;
import com.zinhle.critterkeeper.hazards.Pond;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class ShelterTest {

    @Test
    void keeperWithoutCreatureCannotMove() {
        Shelter shelter = new Shelter(10, 10);
        Keeper keeper = shelter.addKeeper("Zinhle");
        String reason = shelter.tryMove(keeper, 1);
        assertEquals(Common.REASON_NO_CREATURE, reason);
    }

    @Test
    void moveIsRejectedAtTheEdge() {
        Shelter shelter = new Shelter(2, 2);
        Keeper keeper = shelter.addKeeper("Zinhle");
        keeper.adopt(new PuppyCreature("Rex"));
        keeper.setPosition(new Position(1, 1));
        keeper.setFacing(Direction.NORTH);
        String reason = shelter.tryMove(keeper, 5);
        assertEquals(Common.REASON_AT_EDGE, reason);
    }

    @Test
    void pondBlocksMovementForMostCreatures() {
        Shelter shelter = new Shelter(10, 10);
        shelter.addHazard(new Pond(new Position(0, 1)));
        Keeper keeper = shelter.addKeeper("Zinhle");
        keeper.adopt(new PuppyCreature("Rex"));
        keeper.setPosition(new Position(0, 0));
        keeper.setFacing(Direction.NORTH);
        String reason = shelter.tryMove(keeper, 1);
        assertEquals(Common.REASON_BLOCKED, reason);
    }

    @Test
    void rabbitCanEnterMudPuddle() {
        Shelter shelter = new Shelter(10, 10);
        shelter.addHazard(new MudPuddle(new Position(0, 1)));
        Keeper keeper = shelter.addKeeper("Zinhle");
        keeper.adopt(new RabbitCreature("Thumper"));
        keeper.setPosition(new Position(0, 0));
        keeper.setFacing(Direction.NORTH);
        String reason = shelter.tryMove(keeper, 1);
        assertNull(reason);
        assertEquals(new Position(0, 1), keeper.getPosition());
    }

    @Test
    void successfulMoveUpdatesPositionAndCosts() {
        Shelter shelter = new Shelter(10, 10);
        Keeper keeper = shelter.addKeeper("Zinhle");
        keeper.adopt(new PuppyCreature("Rex"));
        keeper.setPosition(new Position(0, 0));
        keeper.setFacing(Direction.EAST);
        int energyBefore = keeper.getCreature().getEnergy();
        int hungerBefore = keeper.getCreature().getHunger();

        String reason = shelter.tryMove(keeper, 1);

        assertNull(reason);
        assertEquals(new Position(1, 0), keeper.getPosition());
        assertEquals(energyBefore - keeper.getCreature().moveEnergyCost(), keeper.getCreature().getEnergy());
        assertEquals(hungerBefore + 1, keeper.getCreature().getHunger());
    }

    @Test
    void multiStepMoveChecksEveryIntermediateHazard() {
        Shelter shelter = new Shelter(10, 10);
        shelter.addHazard(new Pond(new Position(2, 0)));
        Keeper keeper = shelter.addKeeper("Zinhle");
        keeper.adopt(new PuppyCreature("Rex"));
        keeper.setPosition(new Position(0, 0));
        keeper.setFacing(Direction.EAST);

        int energyBefore = keeper.getCreature().getEnergy();
        int hungerBefore = keeper.getCreature().getHunger();

        String reason = shelter.tryMove(keeper, 3);

        assertEquals(Common.REASON_BLOCKED, reason);
        assertEquals(new Position(0, 0), keeper.getPosition());
        assertEquals(energyBefore, keeper.getCreature().getEnergy());
        assertEquals(hungerBefore, keeper.getCreature().getHunger());
    }

    @Test
    void multiStepMoveChecksEveryIntermediateBoundary() {
        Shelter shelter = new Shelter(4, 4);
        Keeper keeper = shelter.addKeeper("Zinhle");
        keeper.adopt(new PuppyCreature("Rex"));
        keeper.setPosition(new Position(1, 0));
        keeper.setFacing(Direction.EAST);

        int energyBefore = keeper.getCreature().getEnergy();

        String reason = shelter.tryMove(keeper, 2);

        assertEquals(Common.REASON_AT_EDGE, reason);
        assertEquals(new Position(1, 0), keeper.getPosition());
        assertEquals(energyBefore, keeper.getCreature().getEnergy());
    }

    @Test
    void successfulMultiStepMoveChargesForEveryStep() {
        Shelter shelter = new Shelter(10, 10);
        Keeper keeper = shelter.addKeeper("Zinhle");
        keeper.adopt(new PuppyCreature("Rex"));
        keeper.setPosition(new Position(0, 0));
        keeper.setFacing(Direction.EAST);

        int energyBefore = keeper.getCreature().getEnergy();
        int hungerBefore = keeper.getCreature().getHunger();

        String reason = shelter.tryMove(keeper, 3);

        assertNull(reason);
        assertEquals(new Position(3, 0), keeper.getPosition());
        assertEquals(energyBefore - (3 * keeper.getCreature().moveEnergyCost()),
                keeper.getCreature().getEnergy());
        assertEquals(hungerBefore + 3, keeper.getCreature().getHunger());
    }

    @Test
    void keeperCannotMoveIntoAnotherKeepersPosition() {
        Shelter shelter = new Shelter(10, 10);
        Keeper movingKeeper = shelter.addKeeper("Zinhle");
        Keeper otherKeeper = shelter.addKeeper("Sam");
        movingKeeper.adopt(new PuppyCreature("Rex"));
        movingKeeper.setPosition(new Position(0, 0));
        movingKeeper.setFacing(Direction.EAST);
        otherKeeper.setPosition(new Position(1, 0));

        int energyBefore = movingKeeper.getCreature().getEnergy();

        String reason = shelter.tryMove(movingKeeper, 1);

        assertEquals(Common.REASON_OCCUPIED, reason);
        assertEquals(new Position(0, 0), movingKeeper.getPosition());
        assertEquals(energyBefore, movingKeeper.getCreature().getEnergy());
    }

    @Test
    void multiStepMoveCannotPassThroughAnotherKeeper() {
        Shelter shelter = new Shelter(10, 10);
        Keeper movingKeeper = shelter.addKeeper("Zinhle");
        Keeper otherKeeper = shelter.addKeeper("Sam");
        movingKeeper.adopt(new PuppyCreature("Rex"));
        movingKeeper.setPosition(new Position(0, 0));
        movingKeeper.setFacing(Direction.EAST);
        otherKeeper.setPosition(new Position(2, 0));

        String reason = shelter.tryMove(movingKeeper, 3);

        assertEquals(Common.REASON_OCCUPIED, reason);
        assertEquals(new Position(0, 0), movingKeeper.getPosition());
    }

    @Test
    void rejectsZeroOrNegativeMovementWithoutChangingState() {
        Shelter shelter = new Shelter(10, 10);
        Keeper keeper = shelter.addKeeper("Zinhle");
        keeper.adopt(new PuppyCreature("Rex"));
        keeper.setPosition(new Position(0, 0));
        keeper.setFacing(Direction.EAST);

        int energyBefore = keeper.getCreature().getEnergy();
        int hungerBefore = keeper.getCreature().getHunger();

        assertEquals(Common.REASON_INVALID_STEPS, shelter.tryMove(keeper, 0));
        assertEquals(Common.REASON_INVALID_STEPS, shelter.tryMove(keeper, -2));
        assertEquals(new Position(0, 0), keeper.getPosition());
        assertEquals(energyBefore, keeper.getCreature().getEnergy());
        assertEquals(hungerBefore, keeper.getCreature().getHunger());
    }

    @Test
    void hazardAtFindsTheRightHazard() {
        Shelter shelter = new Shelter(10, 10);
        Pond pond = new Pond(new Position(3, 3));
        shelter.addHazard(pond);
        assertNotNull(shelter.hazardAt(new Position(3, 3)));
        assertNull(shelter.hazardAt(new Position(4, 4)));
    }
}
