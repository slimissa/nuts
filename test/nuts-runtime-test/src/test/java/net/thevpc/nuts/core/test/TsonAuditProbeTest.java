package net.thevpc.nuts.core.test;

import java.io.StringReader;
import java.util.List;
import net.thevpc.nuts.elem.*;
import net.thevpc.nuts.runtime.standalone.format.tson.parser.*;
import net.thevpc.nuts.runtime.standalone.format.tson.parser.custom.*;
import net.thevpc.nuts.core.test.utils.TestUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class TsonAuditProbeTest {

    @BeforeAll
    static void init() {
        TestUtils.openNewMinTestWorkspace();
    }

    // #1.1 invalid temporal — observe throw vs error token
    @Test
    public void probe_invalid_date() {
        try {
            NElement e = NElementReader.ofTson().read("d: 2025-02-30");
            System.out.println("NO THROW. isErrorTree=" + e.isErrorTree()
                    + " diagnostics=" + e.diagnostics());
        } catch (Throwable t) {
            System.out.println("THREW: " + t.getClass().getName() + ": " + t.getMessage());
        }
    }

    // #1.2 invalid base64
    @Test
    public void probe_invalid_base64() {
        try {
            NElement e = NElementReader.ofTson().read("b: ^[invalid!!]");
            System.out.println("NO THROW. isErrorTree=" + e.isErrorTree()
                    + " diagnostics=" + e.diagnostics());
        } catch (Throwable t) {
            System.out.println("THREW: " + t.getClass().getName() + ": " + t.getMessage());
        }
    }

    // #1.3 unclosed char stream
    @Test
    public void probe_unclosed_char_stream() {
        NElement e = NElementReader.ofTson().read("^foo{unclosed");
        System.out.println("isErrorTree=" + e.isErrorTree()
                + " diagnostics=" + e.diagnostics());
    }

    // #2 unsigned overflow
    @Test
    public void probe_unsigned_overflow() {
        NElement e = NElementReader.ofTson().read("300_u8");
        System.out.println("value=" + e.asNumberValue().get()
                + " type=" + e.type()
                + " isErrorTree=" + e.isErrorTree()
                + " diagnostics=" + e.diagnostics());
    }

    // #3 semicolon2
    @Test
    public void probe_semicolon2() {
        NElement e = NElementReader.ofTson().read("a;;b");
        System.out.println("isErrorTree=" + e.isErrorTree()
                + " diagnostics=" + e.diagnostics());
    }

    // #4 99-16 token stream
    @Test
    public void probe_99_16() {
        TsonCustomLexer lexer = new TsonCustomLexer(new StringReader("price: 99-16"));
        List<NElementTokenImpl> tokens = lexer.all();
        for (NElementTokenImpl t : tokens) {
            System.out.println(t.type() + " image='" + t.image() + "' value=" + t.value());
        }
        NElement e = NElementReader.ofTson().read("price: 99-16");
        System.out.println("AST: " + e);
        System.out.println("isErrorTree=" + e.isErrorTree() + " diagnostics=" + e.diagnostics());
    }

    // #5 temporal round-trip
    @Test
    public void probe_temporal_roundtrip() {
        String[] inputs = {
                "2025-12-01T00:00Z",
                "2025-12-01T00:00:00Z",
                "2025-12-01T00:00:00.5Z",
                "2025-12-01T00:00",
                "10:30:00",
        };
        for (String in : inputs) {
            NElement e = NElementReader.ofTson().read("t: " + in);
            String out = NElementWriter.ofTson().formatterCompact().formatPlain(e);
            System.out.println("IN=[" + in + "] OUT=[" + out + "] SAME=" + out.contains(in));
        }
    }

    // #8 cross-type list nesting
    @Test
    public void probe_cross_type_list() {
        String tson = "▪ Step One\n•• Subtask\n▪ Step Two";
        NElement e = NElementReader.ofTson().read(tson);
        System.out.println("AST: " + e);
        System.out.println("isErrorTree=" + e.isErrorTree() + " diagnostics=" + e.diagnostics());
    }

    // #12 bullet depth cap
    @Test
    public void probe_bullet_depth_cap() {
        String eleven = repeatChar('•', 11) + " deep";  
        NElement e = NElementReader.ofTson().read(eleven);
        System.out.println("AST: " + e);
    }

    private static String repeatChar(char c, int n) {
        char[] buf = new char[n];
        java.util.Arrays.fill(buf, c);
        return new String(buf);
    }
}
