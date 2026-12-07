interface Worior{
    void useWeapon();
    double decreaseRunspeed();
}

interface Mage{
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

    public void takeAttack(double damage){
        if(die()) return;
        double netDamage = Math.max(0, damage - defense);
        hp = hp - netDamage;
        IO.println(name+" hp: "+hp);
    }
    public void attack(RPGcharacter A){
        if(die()) return;
        if(A.die()) return;
        A.takeAttack(this.damage);
        IO.println(name+" attack "+A.name);
        if(A.die()) kill += 2;
        if(kill >= 10) IO.println("You can up level!!");
    }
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
    public void showStatus(){
        if(die()) return;
        IO.println("=== " + name + " (" + job + ") Lv." + level + " ===");
        IO.println("HP: " + hp + " | Mana: " + mana);
        IO.println("ATK: " + damage + " | DEF: " + defense + " | Speed: " + runSpeed);
        IO.println("Ring: " + (ring != null ? ring.name + " [" + ring.rank + "]" : "None"));
        IO.println("Earring: " + (earring != null ? earring.name + " [" + earring.rank + "]" : "None"));
    }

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

    protected boolean die(){
        if(hp<=0){
            IO.println(name+(" is die"));
            return true;
        } return false;
    }

    RPGcharacter(String name, int job){
        this.name = name;
        hp = 100;
        level = 1;
        chooseJob(job);
        updateStatus();
    }
}

class Human extends RPGcharacter implements Worior{
    private double mana = 0;
    private double damage = 2;
    private double runspeed = 0.2;
    private int exp = 2;
    public void useWeapon(){
        if(die()) return;
        super.damage *= damage;
        decreaseRunspeed();
    }
    public double decreaseRunspeed(){
        return super.runSpeed -= super.runSpeed*runspeed;
    }
    private void plusExp(){
        super.kill *= exp;
    }
    @Override
    public void attack(RPGcharacter A){
        int beforeKill = this.kill;
        super.attack(A);
        if(this.kill > beforeKill) plusExp();
    }
    @Override
    protected void updateStatus(){
        super.updateStatus();
        super.mana = 0;
    }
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
    public double decreaseHP(){
        super.hp -= hp;
        die();
        return super.hp;
    }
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
    public void recoverMana(){
        if(die()) return;
        if(super.mana < 50){
            super.mana = Math.min(50, mana + super.mana);
        }
    }
    Witch(String name, int job){
        super(name, job);
    }
}

interface Accessory{
    String name = "";
    RPGcharacter owner = null;
    String rank = "";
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
    double upMana(RPGcharacter A){
        double damage = 0;
        if(rank.equals("Low")) damage = profit*Low;
        else if(rank.equals("Normal")) damage = profit*Normal;
        else damage = profit*Rare;
        A.damage = A.damage+damage;
        return A.damage;
    }
    public void Randomrank(){
        double percent = Math.random();
        if(percent <= 0.1) rank = "Rare";
        else if(percent <= 0.5) rank = "Normal";
        else rank = "Low";
    }
    Ring(String name, String rank, RPGcharacter owner){
        this.name = name;
        this.rank = rank;
        this.owner = owner;
    }
    Ring(String name, String rank){
        this.name = name;
        this.rank = rank;
    }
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
    double upHP(RPGcharacter A){
        double hp = 0;
        if(rank.equals("Low")) hp = profit*Low;
        else if(rank.equals("Normal")) hp = profit*Normal;
        else hp = profit*Rare;
        A.hp = A.hp+hp;
        return A.hp;
    }
    public void Randomrank(){
        double percent = Math.random();
        if(percent <= 0.1) rank = "Rare";
        else if(percent <= 0.5) rank = "Normal";
        else rank = "Low";
    }
    Earring(String name, String rank, RPGcharacter owner){
        this.name = name;
        this.rank = rank;
        this.owner = owner;
    }
    Earring(String name, String rank){
        this.name = name;
        this.rank = rank;
    }
    Earring(String name){
        this.name = name;
        Randomrank();
        allearring[size] = new Earring(name, this.rank);
        size++;
    }
}

class Lab5{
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




