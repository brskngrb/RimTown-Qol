import local.rimtownqol.emi.InfusionWords;

public class InfusionTest {
    static int n;
    static void same(Object got, Object want) { n++; if (!got.equals(want)) throw new AssertionError(got + " is not " + want); }
    static void join(String in, String want) { same(InfusionWords.join(in).replace('\u0001', '_'), want); }
    static void pairs(String in, String want) {
        StringBuilder s = new StringBuilder();
        for (var p : InfusionWords.pairs(in)) s.append(p.name()).append('=').append(p.amount()).append(' ');
        same(s.toString().strip(), want);
    }
    public static void main(String[] a) {
        join("'ordo14 per10", "'ordo14_per10");
        join("'boots of the traveller @thaumcraft iron", "'boots_of_the_traveller @thaumcraft iron");
        join("'ordo14 per10 -iron", "'ordo14_per10 -iron");
        join("-'ordo14 per10", "-'ordo14_per10");
        join("@minecraft 'ordo14 per10 | 'ignis5 aer2", "@minecraft 'ordo14_per10 | 'ignis5_aer2");
        join("player's head x", "player's head x");
        join("\u2019秩序14 混沌10", "\u2019秩序14_混沌10");
        join("iron ,ignis", "iron ,ignis");
        join("'旅行者之靴 'iter25", "'旅行者之靴 'iter25");
        join("'旅行者之靴 & 'iter25 @minecraft", "'旅行者之靴 & 'iter25 @minecraft");
        pairs("iter25", "iter=25");
        pairs("iter", "");
        join("", "");
        pairs("ordo14 per10", "ordo=14 per=10");
        pairs("ordo14per10", "ordo=14 per=10");
        pairs("ordo 14 per x10", "ordo=14 per=10");
        pairs("秩序14、混沌10", "秩序=14 混沌=10");
        pairs("boots of the traveller", "");
        pairs("ordo14 per", "");
        pairs("ordo0", "");
        String boots = "Boots of the Traveller";
        String[] close = {boots, "bootsofthetraveller", "boots", "traveller", "traveller boots", "travellr boots", "travelelr"};
        int last = -1;
        for (String typed : close) { int d = InfusionWords.distance(typed, boots); n++; if (d == InfusionWords.NONE || d < last) throw new AssertionError(typed + " " + d); last = d; }
        for (String[] pair : new String[][]{{"虛無長袍", "虛無祕術使長袍"}, {"護身符", "符文護盾護身符"}, {"void robe", "Void Thaumaturge Robe"}, {"perditoi", "Perditio"}}) { n++; if (InfusionWords.distance(pair[0], pair[1]) == InfusionWords.NONE) throw new AssertionError(pair[0]); }
        for (String typed : new String[]{"zzzz", "鑽石", "wand", "x"}) same(InfusionWords.distance(typed, boots), InfusionWords.NONE);
        System.out.println(n + " infusion word checks OK");
    }
}
