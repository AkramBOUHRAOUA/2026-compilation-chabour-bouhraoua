package fg;

import nasm.*;
import util.graph.*;
import java.util.*;
import java.io.*;

public class Fg implements NasmVisitor<Void> {
    public Nasm nasm;
    public Graph graph;
    Map<NasmInst, Node> inst2Node;
    Map<Node, NasmInst> node2Inst;
    Map<String, NasmInst> label2Inst;

    public Fg(Nasm nasm) {
        this.nasm = nasm;
        this.inst2Node = new HashMap<NasmInst, Node>();
        this.node2Inst = new HashMap<Node, NasmInst>();
        this.label2Inst = new HashMap<String, NasmInst>();
        this.graph = new Graph();

        for (NasmInst inst : nasm.sectionText) {
            Node n = graph.newNode();
            inst2Node.put(inst, n);
            node2Inst.put(n, inst);
            if (inst.label != null && inst.label instanceof NasmLabel) {
                label2Inst.put(((NasmLabel) inst.label).val, inst);
            }
        }

        for (NasmInst inst : nasm.sectionText) {
            inst.accept(this);
        }
    }

    public void affiche(String baseFileName) {
        String fileName;
        PrintStream out = System.out;

        if (baseFileName != null) {
            try {
                baseFileName = baseFileName;
                fileName = baseFileName + ".fg";
                out = new PrintStream(fileName);
            }

            catch (IOException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }

        for (NasmInst nasmInst : nasm.sectionText) {
            Node n = this.inst2Node.get(nasmInst);
            out.print(n + " : ( ");
            for (NodeList q = n.succ(); q != null; q = q.tail) {
                out.print(q.head.toString());
                out.print(" ");
            }
            out.println(")\t" + nasmInst);
        }

    }

    public Void visit(NasmAdd inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmCall inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmDiv inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmMul inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmOr inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmCmp inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmNot inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmPop inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmXor inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmAnd inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmMov inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmPush inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmSub inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmEmpty inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmInst inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        return null;
    }

    public Void visit(NasmJe inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        if (inst.address != null && inst.address instanceof NasmLabel) {
            NasmInst target = label2Inst.get(((NasmLabel) inst.address).val);
            if (target != null)
                graph.addEdge(inst2Node.get(inst), inst2Node.get(target));
        }
        return null;
    }

    public Void visit(NasmExpTimes exp) {
        return null;
    }

    public Void visit(NasmExp exp) {
        return null;
    }

    public Void visit(NasmExpMinus exp) {
        return null;
    }

    public Void visit(NasmJle inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        if (inst.address != null && inst.address instanceof NasmLabel) {
            NasmInst target = label2Inst.get(((NasmLabel) inst.address).val);
            if (target != null)
                graph.addEdge(inst2Node.get(inst), inst2Node.get(target));
        }
        return null;
    }

    public Void visit(NasmJne inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        if (inst.address != null && inst.address instanceof NasmLabel) {
            NasmInst target = label2Inst.get(((NasmLabel) inst.address).val);
            if (target != null)
                graph.addEdge(inst2Node.get(inst), inst2Node.get(target));
        }
        return null;
    }

    public Void visit(NasmJge inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        if (inst.address != null && inst.address instanceof NasmLabel) {
            NasmInst target = label2Inst.get(((NasmLabel) inst.address).val);
            if (target != null)
                graph.addEdge(inst2Node.get(inst), inst2Node.get(target));
        }
        return null;
    }

    public Void visit(NasmJl inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        if (inst.address != null && inst.address instanceof NasmLabel) {
            NasmInst target = label2Inst.get(((NasmLabel) inst.address).val);
            if (target != null)
                graph.addEdge(inst2Node.get(inst), inst2Node.get(target));
        }
        return null;
    }

    public Void visit(NasmJg inst) {
        int index = nasm.sectionText.indexOf(inst);
        if (index != -1 && index < nasm.sectionText.size() - 1) {
            graph.addEdge(inst2Node.get(inst), inst2Node.get(nasm.sectionText.get(index + 1)));
        }
        if (inst.address != null && inst.address instanceof NasmLabel) {
            NasmInst target = label2Inst.get(((NasmLabel) inst.address).val);
            if (target != null)
                graph.addEdge(inst2Node.get(inst), inst2Node.get(target));
        }
        return null;
    }

    public Void visit(NasmJmp inst) {
        if (inst.address != null && inst.address instanceof NasmLabel) {
            NasmInst target = label2Inst.get(((NasmLabel) inst.address).val);
            if (target != null) {
                graph.addEdge(inst2Node.get(inst), inst2Node.get(target));
            }
        }
        return null;
    }

    public Void visit(NasmRet inst) {
        return null;
    }

    public Void visit(NasmInt inst) {
        return null;
    }

    public Void visit(NasmAddress operand) {
        return null;
    }

    public Void visit(NasmConstant operand) {
        return null;
    }

    public Void visit(NasmLabel operand) {
        return null;
    }

    public Void visit(NasmRegister operand) {
        return null;
    }

    public Void visit(NasmResb pseudoInst) {
        return null;
    }

    public Void visit(NasmResw pseudoInst) {
        return null;
    }

    public Void visit(NasmResd pseudoInst) {
        return null;
    }

    public Void visit(NasmResq pseudoInst) {
        return null;
    }

    public Void visit(NasmRest pseudoInst) {
        return null;
    }

    public Void visit(NasmExpPlus exp) {
        return null;
    }
}