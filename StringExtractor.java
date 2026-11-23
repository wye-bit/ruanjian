import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 软件工程实验四 B3：从源文件中提取所有字符串（双引号之间的文本），
 * 其中反斜杠会转义下一个字符，输出时需要做反转义处理。
 *
 * 本程序用显式的有限状态机（FSM）实现，状态划分与 UML 状态图一一对应：
 *   SCAN(扫描源文件) --读到 "--> IN_STRING(字符串内部) --读到 \\ --> ESCAPE(转义处理)
 *   ESCAPE --任意字符 c--> IN_STRING（只保留 c 本身，完成反转义）
 *   IN_STRING --读到未转义的 " --> 输出缓冲区内容 --> SCAN
 */
public class StringExtractor {

    /** 状态枚举，直接对应状态图中的状态节点 */
    public enum State {
        SCAN,       // 扫描源文件（正常状态）
        IN_STRING,  // 字符串内部
        ESCAPE,     // 转义处理
        DONE        // 结束
    }

    private State state = State.SCAN;
    private final StringBuilder buffer = new StringBuilder();
    private final List<String> strings = new ArrayList<>();

    /** 输入一个字符，驱动状态机完成一次状态迁移 */
    public void step(char c) {
        switch (state) {
            case SCAN:
                if (c == '\"') {                 // 迁移：SCAN -> IN_STRING
                    buffer.setLength(0);
                    state = State.IN_STRING;
                }                                 // 其余字符自环，忽略
                break;
            case IN_STRING:
                if (c == '\\') {                  // 迁移：IN_STRING -> ESCAPE
                    state = State.ESCAPE;
                } else if (c == '\"') {           // 迁移：IN_STRING -> 输出 -> SCAN
                    strings.add(buffer.toString());
                    buffer.setLength(0);
                    state = State.SCAN;
                } else {                          // 自环：普通字符追加到缓冲区
                    buffer.append(c);
                }
                break;
            case ESCAPE:
                buffer.append(c);                 // 反转义：只保留被转义的字符本身
                state = State.IN_STRING;          // 迁移：ESCAPE -> IN_STRING
                break;
            default:
                break;
        }
    }

    /** 对整段文本运行状态机 */
    public void run(String text) {
        for (char c : text.toCharArray()) {
            step(c);
        }
        state = State.DONE;                       // 迁移：-> DONE
    }

    public List<String> getStrings() {
        return strings;
    }

    public State getState() {
        return state;
    }

    public static void main(String[] args) throws IOException {
        String text;
        if (args.length > 0) {
            text = Files.readString(Path.of(args[0]), StandardCharsets.UTF_8);
        } else {
            text = "String a = \"\\\"Hello World!\\\"\";";
        }
        StringExtractor machine = new StringExtractor();
        machine.run(text);
        System.out.println("=== 输入源文件 ===");
        System.out.print(text);
        System.out.println();
        System.out.println("=== 提取到的字符串（共 " + machine.getStrings().size() + " 个）===");
        int i = 1;
        for (String s : machine.getStrings()) {
            System.out.println(i++ + ": " + s);
        }
    }
}
