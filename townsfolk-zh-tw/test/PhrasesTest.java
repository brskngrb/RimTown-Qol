import java.nio.file.*;
import java.util.*;
import local.townsfolkzhtw.Phrases;

public class PhrasesTest {
    static int bad;
    static void is(Phrases p, String en, String zh) { String got = p.translate(en); if (!got.equals(zh)) { bad++; System.out.println("BAD " + en + "\n  got  " + got + "\n  want " + zh); } }
    public static void main(String[] a) {
        Phrases p = new Phrases(s -> Map.of("oak log", "block.minecraft.oak_log", "bone", "item.minecraft.bone", "zombie", "entity.minecraft.zombie").get(s), s -> s.equals("Eli"));
        String oak = "\uE000block.minecraft.oak_log\uE001";
        is(p, "Wren Vale", "蕾恩·維爾"); is(p, "Eli", "Eli"); is(p, "Oakhollow 2", "奧克霍洛 2"); is(p, "Steve", "Steve"); is(p, "Coldhaven", "科爾德黑文");
        is(p, "Noah Vale and Ruth Eden", "諾亞·維爾與露絲·伊登");
        is(p, "\"Morning, Steve. Keeping well?\"", "「早安，Steve。最近好嗎？」");
        is(p, "\"Today, noah Vale married Ruth. A good match, I thought.\"", "「今天，諾亞·維爾與露絲結婚了。我覺得很登對。」");
        is(p, "\"3 days back, wren Vale took 5 emeralds from the town stores (nobody saw). Bolt your door, that's my advice.\"", "「3 天前，蕾恩·維爾從村庫拿走 5 綠寶石（沒有人看到）。我的建議是，把門閂好。」");
        is(p, "Oakhollow: Noah Vale and Ruth Eden are to be married in 3 days.", "奧克霍洛：諾亞·維爾與露絲·伊登將在 3 天後結婚。");
        is(p, "Oakhollow: 9:30pm, and all's well.", "奧克霍洛：下午 9:30，一切平安。");
        is(p, "Oakhollow: 9pm. A quiet night.", "奧克霍洛：下午 9 點。今晚很平靜。");
        is(p, "Oyez! Sunday, day 5 of year 2.", "肅靜！今天是星期日，第 2 年第 5 天。");
        is(p, "The wedding of Noah Vale and Ruth Eden at the church, 10am to 11:30am - family and friends are invited, and the couple have the day off.", "諾亞·維爾與露絲·伊登的婚禮，地點在教堂，上午 10 點到上午 11:30，邀請親友參加，新人當天放假。");
        is(p, "  Farmer, 3y (2 children) - Small House", "  農夫，3 歲（2 個孩子），小型房屋");
        is(p, "Wren thanks you for the 3 Oak Log.", "蕾恩謝謝你送的 3 個" + oak + "。");
        is(p, "Oakhollow: Wren Vale is back from exploring a ruined portal, with 3 oak log, bone and 2 bone and more!", "奧克霍洛：蕾恩·維爾探索廢棄傳送門回來了，帶回 3 個" + oak + "、\uE000item.minecraft.bone\uE001、2 個\uE000item.minecraft.bone\uE001等等！");
        is(p, "Buildings: Farm x2, Small House x1", "建築：農場 ×2、小型房屋 ×1");
        is(p, "Tax: 1 per worker/day   Treasury banked: 5   Hours: 1000-11000", "稅金：每位工人每天 1  村庫存款：5  工時：1000-11000");
        is(p, "3 emeralds, +4 mayor's regard  -  2/16 carried  -  5d left", "3 綠寶石，村長好感 +4  －  已帶 2/16  －  剩 5 天");
        is(p, "Oakhollow: 12.50 emeralds in tax, 1 emerald donated to the church (3 from the town purse), 2 emeralds left in the collection box, 1 emerald drawn by the clergy", "奧克霍洛：收稅 12.50 綠寶石，捐給教堂 1 綠寶石（其中 3 來自村庫），奉獻箱收到 2 綠寶石，神職人員領走 1 綠寶石");
        is(p, "Riding down Zombie", "騎馬追擊\uE000entity.minecraft.zombie\uE001");
        is(p, "\"We've 3 children, and every one of them louder than the last.\"", "「我們有 3 個孩子，而且一個比一個吵。」");
        is(p, "\"I'm a tavern keeper. Beer, beds and other people's troubles. In that order.\"", "「我是酒館老闆。啤酒、床位，還有別人的煩惱。照這個順序。」");
        is(p, "Oakhollow: Noah Vale has died, aged 280 days. Their 3.20 emeralds pass to 2 of their family.", "奧克霍洛：諾亞·維爾去世了，享年 280 天。遺留的 3.20 綠寶石由 2 位家人繼承。");
        is(p, "Marked as Farm for Oakhollow  (3 work spot(s))", "已為奧克霍洛標記為農場（3 個工作點）");
        is(p, "\"Between us, Steve saw to the notice about wanted: 16 bread for the storehouse.\"", "「偷偷告訴你，Steve完成了告示上的事：徵求：16 個麵包送進倉庫。」");
        is(p, "The village has no Small House. Mark one out.", "村莊沒有小型房屋，請劃設一座。");
        is(p, "\"I'd sleep better with the yard lit.\" - Wren pays nothing, but will not forget it.", "「院子亮一點，我會睡得比較安穩。」蕾恩沒有酬勞可給，但會記住這份恩情。");
        is(p, "Held for murder - Awaiting your judgement", "因謀殺被拘留－等待你裁決"); is(p, "10 / 20", "10 / 20"); is(p, "蕾恩 維爾", "蕾恩·維爾"); is(p, "\"Today, noah Vale turns 3.. There was cake. There is always cake.\"", "「今天，諾亞·維爾滿 3 歲。有蛋糕。每次都有蛋糕。」"); is(p, "Nahum: ", "那鴻："); is(p, "這是中文", "這是中文");
        System.out.println(bad == 0 ? "phrases OK" : bad + " BAD"); if (bad > 0) System.exit(1);
    }
}
