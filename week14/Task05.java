public class Task05 {
    interface Combatant {
        int getAttackPower();
        int getDefenseRating();
    }

    static class BaseWarrior implements Combatant {
        @Override
        public int getAttackPower() {
            return 25;
        }

        @Override
        public int getDefenseRating() {
            return 15;
        }
    }

    static class SteelArmorDecorator implements Combatant {
        private final Combatant wrapped;

        public SteelArmorDecorator(Combatant wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public int getAttackPower() {
            return wrapped.getAttackPower();
        }

        @Override
        public int getDefenseRating() {
            return wrapped.getDefenseRating() + 20;
        }
    }

    static class FlamingSwordDecorator implements Combatant {
        private final Combatant wrapped;

        public FlamingSwordDecorator(Combatant wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public int getAttackPower() {
            return wrapped.getAttackPower() + 18;
        }

        @Override
        public int getDefenseRating() {
            return wrapped.getDefenseRating();
        }
    }

    static class TemporaryShieldSpell implements Combatant {
        private final Combatant wrapped;

        public TemporaryShieldSpell(Combatant wrapped) {
            this.wrapped = wrapped;
        }

        public Combatant unwrap() {
            return wrapped;
        }

        @Override
        public int getAttackPower() {
            return wrapped.getAttackPower();
        }

        @Override
        public int getDefenseRating() {
            return wrapped.getDefenseRating() + 30;
        }
    }

    public static void main(String[] args) {
        Combatant geared = new FlamingSwordDecorator(new SteelArmorDecorator(new BaseWarrior()));
        TemporaryShieldSpell buffed = new TemporaryShieldSpell(geared);
        System.out.println("Buffed -> ATK=" + buffed.getAttackPower() + ", DEF=" + buffed.getDefenseRating());
        Combatant afterSpell = buffed.unwrap();
        System.out.println("After Spell Expires -> ATK=" + afterSpell.getAttackPower() + ", DEF=" + afterSpell.getDefenseRating());
    }
}
