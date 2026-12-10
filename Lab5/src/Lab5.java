interface Warrior{
    /** Uses the character's weapon to boost attack.
     *  effects: modifies the character's damage and runSpeed
     */
    void useWeapon();

    /** Lowers the character's run speed.
     *  effects: modifies the character's runSpeed
     *  @return the character's new runSpeed
     */
    double decreaseRunspeed();
}

interface Mage{
    /** Pays HP as the cost of using magic.
     *  effects: modifies the character's hp
     *  @return the character's hp after the decrease
     */
    double decreaseHP();
}

class RPGcharacter{
    String name;
    String job = "";
    public int kill;
    protected int level;
    protected double hp;
    protected double damage;
    protected double defense;
    protected double mana;
    protected double runSpeed;
    private String[] accessory;
    private static int worrior = 1;
    private static int mage = 2;
    private static int basedamage = 2;
    private static int basedefense = 0;
    private static int baserun = 50;
    private static int basemana = 50;
    Ring ring;
    Earring earring;

    /** Receives an attack and loses HP.
     *  effects: if this character is dead, prints "<name> is die"
     *           and nothing else changes
     *  effects: otherwise hp is reduced by max(0, damage - defense)
     *  effects: "<name> hp: <hp>" printed
     *  @param damage attack power of the attacker, must be >= 0
     */
    public void takeAttack(double damage){
        if(die()) return;
        double netDamage = Math.max(0, damage - defense);
        hp = hp - netDamage;
        IO.println(name+" hp: "+hp);
    }

    /** Attacks another character.
     *  effects: if this character or A is dead, prints "<name> is die"
     *           and nothing else changes
     *  effects: modifies A.hp by calling A.takeAttack(this.damage)
     *  effects: "<name> attack <A.name>" printed
     *  effects: if A dies from this attack, "<A.name> is die" printed
     *           and kill increases by 2
     *  effects: "You can up level!!" printed if kill >= 10
     *  @param A the character to attack, must not be null
     */
    public void attack(RPGcharacter A){
        if(die()) return;
        if(A.die()) return;
        A.takeAttack(this.damage);
        IO.println(name+" attack "+A.name);
        if(A.die()) kill += 2;
        if(kill >= 10) IO.println("You can up level!!");
    }

    /** Levels up the character if it has enough kills.
     *  effects: if this character is dead, prints "<name> is die"
     *           and nothing else changes
     *  effects: if kill >= 10, level increases by 1, kill decreases by 10,
     *           and all stats are recalculated by updateStatus()
     *           (hp is restored to full)
     *  effects: otherwise "<kill/2>kill for up level" printed
     */
    public void uplevel(){
        if(die()) return;
        if(kill >= 10){
            level++;
            kill -= 10;
            updateStatus();
        }else{
            IO.println(kill/2+"kill for up level");
            return;
        }
    }

    /** Equips the ring or earring with the given name.
     *  effects: if this character is dead, prints "<name> is die"
     *           and nothing else changes
     *  effects: if a ring with this name exists in Ring.allring,
     *           ring is set to a new Ring with that name and rank
     *           (replacing any old ring), then stats are recalculated
     *  effects: else if an earring with this name exists in
     *           Earring.allearring, earring is set the same way,
     *           then stats are recalculated
     *  effects: "Accessory not found: <accessory>" printed if not found
     *  @param accessory name of the accessory, must not be null
     */
    public void equipAccessory(String accessory){
        if(die()) return;
        for(int i=0; i<Ring.size; i++){
            if(Ring.allring[i] != null && Ring.allring[i].name.equals(accessory)){
                this.ring = new Ring(accessory, Ring.allring[i].rank, this);
                updateStatus();
                return;
            }
        }

        for (int i = 0; i < Earring.size; i++) {
            if (Earring.allearring[i] != null && Earring.allearring[i].name.equals(accessory)) {
                this.earring = new Earring(accessory, Earring.allearring[i].rank, this);
                updateStatus();
                return;
            }
        }
        IO.println("Accessory not found: " + accessory);
    }

    /** Removes the equipped ring or earring with the given name.
     *  effects: if this character is dead, prints "<name> is die"
     *           and nothing else changes
     *  effects: if the worn ring has this name, its owner is set to null,
     *           ring is set to null, stats are recalculated and
     *           "<name> unequipped ring: <accessory>" printed
     *  effects: else if the worn earring has this name, the same is done
     *           for earring and "<name> unequipped earring: <accessory>" printed
     *  effects: otherwise "<name> not wearing: <accessory>" printed
     *  @param accessory name of the accessory to remove, must not be null
     */
    public void unequipAccessory(String accessory){
        if(die()) return;
        if(ring != null && ring.name.equals(accessory)){
            ring.owner = null;
            ring = null;
            updateStatus();
            IO.println(name+" unequipped ring: " + accessory);
        }else if(earring != null && earring.name.equals(accessory)){
            earring.owner = null;
            earring = null;
            updateStatus();
            IO.println(name+" unequipped earring: " + accessory);
        } else IO.println(name+" not wearing: "+accessory);
    }

    /** Shows the character's current status.
     *  effects: if this character is dead, prints "<name> is die" only
     *  effects: otherwise prints name, job, level, hp, mana, damage,
     *           defense, runSpeed, and the equipped ring and earring
     *           ("None" if not equipped)
     */
    public void showStatus(){
        if(die()) return;
        IO.println("=== " + name + " (" + job + ") Lv." + level + " ===");
        IO.println("HP: " + hp + " | Mana: " + mana);
        IO.println("ATK: " + damage + " | DEF: " + defense + " | Speed: " + runSpeed);
        IO.println("Ring: " + (ring != null ? ring.name + " [" + ring.rank + "]" : "None"));
        IO.println("Earring: " + (earring != null ? earring.name + " [" + earring.rank + "]" : "None"));
    }

    /** Recalculates every stat from level and equipped accessories.
     *  effects: hp = 100 + 10*level (overwrites current hp),
     *           damage = 2, defense = 0, mana = 50,
     *           runSpeed = 50*(0.1 + 0.03*level)
     *  effects: if ring != null, damage increases by the ring's bonus
     *  effects: if earring != null, hp increases by the earring's bonus
     *  effects: runSpeed is set to 0 if it is negative
     *  effects: any temporary boosts (useWeapon, useMagic) are lost
     */
    protected void updateStatus(){
        hp = 100+10*level;
        damage = basedamage;
        defense = basedefense;
        runSpeed = baserun*(0.1 + 0.03 * level);
        mana = basemana;
        if(ring != null){
            ring.upMana(this);
        }
        if(earring != null){
            earring.upHP(this);
        }
        runSpeed = Math.max(0, runSpeed);
    }

    /** Chooses a job for the character (only once).
     *  effects: "<name> is die" printed if the character is dead
     *           (but the method still continues)
     *  effects: if job is already set, "<name> already in <job>" printed
     *           and job is not changed
     *  effects: if choose == 1, job = "worior" and "<name> is worior" printed
     *  effects: if choose == 2, job = "mage" and "<name> is mage" printed
     *  effects: otherwise "Please choose only 1:worior or 2:mage" printed
     *  @param choose job number, should be 1 (worior) or 2 (mage)
     */
    public void chooseJob(int choose){
        die();
        if(!job.equals("")){
            IO.println(name+" already in "+job);
            return;
        }
        if(choose == worrior){
            job = "worior";
            IO.println(name+" is worior");
        }
        else if(choose == mage){
            job = "mage";
            IO.println(name+" is mage");
        }else {
            IO.println("Please choose only 1:worior or 2:mage");
            return;
        }
    }

    /** Checks whether the character is dead.
     *  effects: "<name> is die" printed if hp <= 0
     *  @return true if hp <= 0, false otherwise
     */
    protected boolean die(){
        if(hp<=0){
            IO.println(name+(" is die"));
            return true;
        } return false;
    }

    /** Creates a level 1 character.
     *  effects: sets name, level = 1, chooses job, then sets all
     *           stats with updateStatus()
     *  @param name character name, must not be null
     *  @param job  job number, should be 1 (worior) or 2 (mage)
     */
    RPGcharacter(String name, int job){
        this.name = name;
        hp = 100;
        level = 1;
        chooseJob(job);
        updateStatus();
    }
}

class Human extends RPGcharacter implements Warrior{
    private double mana = 0;
    private double damage = 2;
    private double runspeed = 0.2;
    private int exp = 2;

    /** Uses a weapon: doubles attack but slows down.
     *  effects: if this character is dead, prints "<name> is die"
     *           and nothing else changes
     *  effects: damage is multiplied by 2
     *  effects: runSpeed is reduced by 20%
     *  effects: the boost stacks on every call and is lost when
     *           updateStatus() runs
     */
    public void useWeapon(){
        if(die()) return;
        super.damage *= damage;
        decreaseRunspeed();
    }

    /** Reduces run speed by 20%.
     *  effects: runSpeed = runSpeed * 0.8 (even if the character is dead)
     *  @return the new runSpeed
     */
    public double decreaseRunspeed(){
        return super.runSpeed -= super.runSpeed*runspeed;
    }

    /** Doubles the kill count as an EXP bonus.
     *  effects: kill is multiplied by 2
     */
    private void plusExp(){
        super.kill *= exp;
    }

    /** Attacks another character, with an EXP bonus on a kill.
     *  effects: same as RPGcharacter.attack(A)
     *  effects: if this attack kills A, kill is then multiplied by 2
     *  @param A the character to attack, must not be null
     */
    @Override
    public void attack(RPGcharacter A){
        int beforeKill = this.kill;
        super.attack(A);
        if(this.kill > beforeKill) plusExp();
    }

    /** Recalculates stats; a Human never has mana.
     *  effects: same as RPGcharacter.updateStatus()
     *  effects: mana is then set to 0
     */
    @Override
    protected void updateStatus(){
        super.updateStatus();
        super.mana = 0;
    }

    /** Creates a level 1 Human with 0 mana.
     *  @param name character name, must not be null
     *  @param job  job number, should be 1 (worior)
     */
    Human(String name, int job){
        super(name, job);
        super.mana = mana;
    }
}

class Witch extends RPGcharacter implements Mage{
    private double hp = 5;
    private double damage = 2;
    private double manaCost = 20;
    private double mana = 20;

    /** Pays 5 HP as the cost of magic.
     *  effects: hp is reduced by 5 (even if already dead)
     *  effects: "<name> is die" printed if hp becomes <= 0
     *  @return hp after the decrease
     */
    public double decreaseHP(){
        super.hp -= hp;
        die();
        return super.hp;
    }

    /** Casts magic to double attack power.
     *  effects: if this character is dead, prints "<name> is die"
     *           and nothing else changes
     *  effects: if mana >= 20, mana is reduced by 20, damage is
     *           multiplied by 2 and hp is reduced by 5
     *  effects: otherwise "<name> has not enough mana!" printed
     */
    public void useMagic(){
        if(die()) return;
        if(super.mana >= manaCost){
            super.mana -= manaCost;
            super.damage *= damage;
            decreaseHP();
        } else {
            IO.println(name + " has not enough mana!");
        }
    }

    /** Recovers mana.
     *  effects: if this character is dead, prints "<name> is die"
     *           and nothing else changes
     *  effects: if mana < 50, mana increases by 20 but not above 50
     */
    public void recoverMana(){
        if(die()) return;
        if(super.mana < 50){
            super.mana = Math.min(50, mana + super.mana);
        }
    }

    /** Creates a level 1 Witch.
     *  @param name character name, must not be null
     *  @param job  job number, should be 2 (mage)
     */
    Witch(String name, int job){
        super(name, job);
    }
}

interface Accessory{
    String name = "";
    RPGcharacter owner = null;
    String rank = "";

    /** Gives the accessory a random rank.
     *  effects: modifies rank to "Rare", "Normal" or "Low"
     */
    void Randomrank();
}

class Ring implements Accessory{
    String name;
    RPGcharacter owner;
    String rank;
    static Ring[] allring = new Ring[100];
    static int size;
    private static double profit = 2;
    private static double Low = 0.3;
    private static double Normal = 0.7;
    private static double Rare = 1;

    /** Adds this ring's bonus to A's attack (despite the name,
     *  it changes damage, not mana).
     *  effects: A.damage increases by 0.6 (Low), 1.4 (Normal)
     *           or 2 (Rare or any other rank)
     *  @param A character receiving the bonus, must not be null
     *  @return A's new damage
     *  requires: rank is not null
     */
    double upMana(RPGcharacter A){
        double damage = 0;
        if(rank.equals("Low")) damage = profit*Low;
        else if(rank.equals("Normal")) damage = profit*Normal;
        else damage = profit*Rare;
        A.damage = A.damage+damage;
        return A.damage;
    }

    /** Gives this ring a random rank.
     *  effects: rank = "Rare" (10%), "Normal" (40%) or "Low" (50%)
     */
    public void Randomrank(){
        double percent = Math.random();
        if(percent <= 0.1) rank = "Rare";
        else if(percent <= 0.5) rank = "Normal";
        else rank = "Low";
    }

    /** Creates a ring worn by owner. Not added to allring.
     *  @param name  ring name, must not be null
     *  @param rank  "Low", "Normal" or "Rare"
     *  @param owner character wearing this ring
     */
    Ring(String name, String rank, RPGcharacter owner){
        this.name = name;
        this.rank = rank;
        this.owner = owner;
    }

    /** Creates a ring with no owner. Not added to allring.
     *  @param name ring name, must not be null
     *  @param rank "Low", "Normal" or "Rare"
     */
    Ring(String name, String rank){
        this.name = name;
        this.rank = rank;
    }

    /** Creates a new ring with a random rank and registers it.
     *  effects: rank is set randomly
     *  effects: a copy (same name and rank) is stored in
     *           allring[size] and size increases by 1
     *  @param name ring name, must not be null
     *  requires: size < 100, otherwise ArrayIndexOutOfBoundsException
     */
    Ring(String name){
        this.name = name;
        Randomrank();
        allring[size] = new Ring(name, this.rank);
        size++;
    }
}

class Earring implements Accessory{
    String name;
    RPGcharacter owner;
    String rank;
    static Earring[] allearring = new Earring[100];
    static int size;
    private static double profit = 2;
    private static double Low = 0.3;
    private static double Normal = 0.7;
    private static double Rare = 1;

    /** Adds this earring's bonus to A's HP.
     *  effects: A.hp increases by 0.6 (Low), 1.4 (Normal)
     *           or 2 (Rare or any other rank)
     *  @param A character receiving the bonus, must not be null
     *  @return A's new hp
     *  requires: rank is not null
     */
    double upHP(RPGcharacter A){
        double hp = 0;
        if(rank.equals("Low")) hp = profit*Low;
        else if(rank.equals("Normal")) hp = profit*Normal;
        else hp = profit*Rare;
        A.hp = A.hp+hp;
        return A.hp;
    }

    /** Gives this earring a random rank.
     *  effects: rank = "Rare" (10%), "Normal" (40%) or "Low" (50%)
     */
    public void Randomrank(){
        double percent = Math.random();
        if(percent <= 0.1) rank = "Rare";
        else if(percent <= 0.5) rank = "Normal";
        else rank = "Low";
    }

    /** Creates an earring worn by owner. Not added to allearring.
     *  @param name  earring name, must not be null
     *  @param rank  "Low", "Normal" or "Rare"
     *  @param owner character wearing this earring
     */
    Earring(String name, String rank, RPGcharacter owner){
        this.name = name;
        this.rank = rank;
        this.owner = owner;
    }

    /** Creates an earring with no owner. Not added to allearring.
     *  @param name earring name, must not be null
     *  @param rank "Low", "Normal" or "Rare"
     */
    Earring(String name, String rank){
        this.name = name;
        this.rank = rank;
    }

    /** Creates a new earring with a random rank and registers it.
     *  effects: rank is set randomly
     *  effects: a copy (same name and rank) is stored in
     *           allearring[size] and size increases by 1
     *  @param name earring name, must not be null
     *  requires: size < 100, otherwise ArrayIndexOutOfBoundsException
     */
    Earring(String name){
        this.name = name;
        Randomrank();
        allearring[size] = new Earring(name, this.rank);
        size++;
    }
}

class Lab5{
    /** Runs a demo battle between a Human and a Witch.
     *  effects: creates one ring and one earring, two characters,
     *           and prints the results of equipping, attacking
     *           and unequipping
     *  @param args not used
     */
    public static void main(String[] args) {
        new Ring("Ruby Ring");
        new Earring("Pearl Earring");

        Human hero = new Human("Arthur", 1);
        Witch enemy = new Witch("Morgana", 2);

        hero.equipAccessory("Ruby Ring");
        hero.equipAccessory("Pearl Earring");
        hero.useWeapon();
        hero.showStatus();

        enemy.useMagic();
        enemy.showStatus();

        hero.attack(enemy);
        hero.unequipAccessory("Ruby Ring");
        hero.showStatus();
    }
}