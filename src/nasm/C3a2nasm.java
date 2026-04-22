package nasm;
import java.util.*;
import ts.*;
import c3a.*;

public class C3a2nasm implements C3aVisitor <NasmOperand> {
    private C3a c3a;
    private Nasm nasm;
    private Ts tableGlobale;
    private TsItemFct currentFct;
    private NasmRegister esp;
    private NasmRegister ebp;
    
    public C3a2nasm(C3a c3a, Ts tableGlobale){
        this.c3a = c3a;
        nasm = new Nasm(tableGlobale);
        nasm.setTempCounter(c3a.getTempCounter());

        this.tableGlobale = tableGlobale;
        this.currentFct = null;
        
        esp = new NasmRegister(-1);
        esp.colorRegister(Nasm.REG_ESP);

        ebp = new NasmRegister(-1);
        ebp.colorRegister(Nasm.REG_EBP);
        
        visit(this.c3a);
    }
    
    public Nasm getNasm(){return nasm;}
    
    public NasmOperand getLabelFromC3aInst(C3aInst inst){
        return (inst.label != null) ? inst.label.accept(this) : null;
    }
    
    public NasmOperand visit(C3a c3a) {
        for (C3aInst inst : c3a.listeInst) {
            inst.accept(this);
        }
        return null;
    }

    // INSTRUCTIONS DE BASE
    public NasmOperand visit(C3aInstAdd inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        NasmOperand dest = inst.result.accept(this);
        nasm.ajouteInst(new NasmMov(label, dest, inst.op1.accept(this), ""));
        nasm.ajouteInst(new NasmAdd(null, dest, inst.op2.accept(this), ""));
        return null;
    }

    public NasmOperand visit(C3aInstSub inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        NasmOperand dest = inst.result.accept(this);
        nasm.ajouteInst(new NasmMov(label, dest, inst.op1.accept(this), ""));
        nasm.ajouteInst(new NasmSub(null, dest, inst.op2.accept(this), ""));
        return null;
    }

    public NasmOperand visit(C3aInstMult inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        NasmOperand dest = inst.result.accept(this);
        nasm.ajouteInst(new NasmMov(label, dest, inst.op1.accept(this), ""));
        nasm.ajouteInst(new NasmMul(null, dest, inst.op2.accept(this), ""));
        return null;
    }

    public NasmOperand visit(C3aInstDiv inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        NasmRegister eax = nasm.newRegister();
        eax.colorRegister(Nasm.REG_EAX);
        NasmRegister edx = nasm.newRegister();
        edx.colorRegister(Nasm.REG_EDX);

        NasmOperand op1 = inst.op1.accept(this);
        NasmOperand op2 = inst.op2.accept(this);
        NasmOperand dest = inst.result.accept(this);

        nasm.ajouteInst(new NasmMov(label, eax, op1, ""));
        NasmRegister regOp2 = nasm.newRegister();
        nasm.ajouteInst(new NasmMov(null, regOp2, op2, ""));
        nasm.ajouteInst(new NasmMov(null, edx, new NasmConstant(0), ""));
        
        nasm.ajouteInst(new NasmDiv(null, regOp2, ""));
        
        nasm.ajouteInst(new NasmMov(null, dest, eax, ""));
        return null;
    }

    public NasmOperand visit(C3aInstAffect inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        nasm.ajouteInst(new NasmMov(label, inst.result.accept(this), inst.op1.accept(this), ""));
        return null;
    }

    // SAUTS ET CONDITIONS
    public NasmOperand visit(C3aInstJumpIfLess inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        nasm.ajouteInst(new NasmCmp(label, inst.op1.accept(this), inst.op2.accept(this), ""));
        nasm.ajouteInst(new NasmJl(null, inst.result.accept(this), ""));
        return null;
    }

    public NasmOperand visit(C3aInstJumpIfEqual inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        nasm.ajouteInst(new NasmCmp(label, inst.op1.accept(this), inst.op2.accept(this), ""));
        nasm.ajouteInst(new NasmJe(null, inst.result.accept(this), ""));
        return null;
    }

    public NasmOperand visit(C3aInstJumpIfNotEqual inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        nasm.ajouteInst(new NasmCmp(label, inst.op1.accept(this), inst.op2.accept(this), ""));
        nasm.ajouteInst(new NasmJne(null, inst.result.accept(this), ""));
        return null;
    }

    public NasmOperand visit(C3aInstJump inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        nasm.ajouteInst(new NasmJmp(label, inst.result.accept(this), ""));
        return null;
    }

    // APPELS DE FONCTIONS ET GESTION DE LA PILE
    public NasmOperand visit(C3aInstFBegin inst) {
        this.currentFct = inst.val;
        NasmLabel funcLabel = new NasmLabel(inst.val.getIdentif());
        
        nasm.ajouteInst(new NasmPush(funcLabel, ebp, ""));
        nasm.ajouteInst(new NasmMov(null, ebp, esp, ""));
        
        int varsSize = this.currentFct.getTable().getAdrVarCourante();
        nasm.ajouteInst(new NasmSub(null, esp, new NasmConstant(varsSize), ""));
        return null;
    }

    public NasmOperand visit(C3aInstFEnd inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        int varsSize = this.currentFct.getTable().getAdrVarCourante();
        nasm.ajouteInst(new NasmAdd(label, esp, new NasmConstant(varsSize), ""));
        nasm.ajouteInst(new NasmPop(null, ebp, ""));
        nasm.ajouteInst(new NasmRet(null, ""));
        this.currentFct = null;
        return null;
    }

    public NasmOperand visit(C3aInstParam inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        nasm.ajouteInst(new NasmPush(label, inst.op1.accept(this), ""));
        return null;
    }

    public NasmOperand visit(C3aInstCall inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        nasm.ajouteInst(new NasmSub(label, esp, new NasmConstant(4), ""));
        nasm.ajouteInst(new NasmCall(null, inst.op1.accept(this), ""));
        
        if (inst.result != null) {
            nasm.ajouteInst(new NasmPop(null, inst.result.accept(this), ""));
        } else {
            NasmRegister temp = nasm.newRegister();
            nasm.ajouteInst(new NasmPop(null, temp, ""));
        }
        
        int nbArgs = ((C3aFunction)inst.op1).val.getNbArgs();
        if (nbArgs > 0) {
            nasm.ajouteInst(new NasmAdd(null, esp, new NasmConstant(nbArgs * 4), ""));
        }
        return null;
    }

    public NasmOperand visit(C3aInstReturn inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        NasmAddress retAddr = new NasmAddress(new NasmExpPlus(ebp, new NasmConstant(8)), NasmSize.DWORD);
        nasm.ajouteInst(new NasmMov(label, retAddr, inst.op1.accept(this), ""));
        return null;
    }

    // ENTREES ET SORTIES
    public NasmOperand visit(C3aInstRead inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        NasmRegister eax = nasm.newRegister();
        eax.colorRegister(Nasm.REG_EAX);
        
        nasm.ajouteInst(new NasmMov(label, eax, new NasmLabel("sinput"), ""));
        nasm.ajouteInst(new NasmCall(null, new NasmLabel("readline"), ""));
        nasm.ajouteInst(new NasmCall(null, new NasmLabel("atoi"), ""));
        nasm.ajouteInst(new NasmMov(null, inst.result.accept(this), eax, ""));
        return null;
    }

    public NasmOperand visit(C3aInstWrite inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        NasmRegister eax = nasm.newRegister();
        eax.colorRegister(Nasm.REG_EAX);
        
        nasm.ajouteInst(new NasmMov(label, eax, inst.op1.accept(this), ""));
        nasm.ajouteInst(new NasmCall(null, new NasmLabel("iprintLF"), ""));
        return null;
    }

    public NasmOperand visit(C3aInstStop inst) {
        NasmOperand label = getLabelFromC3aInst(inst);
        NasmRegister eax = nasm.newRegister();
        eax.colorRegister(Nasm.REG_EAX);
        
        nasm.ajouteInst(new NasmMov(label, eax, new NasmConstant(1), ""));
        nasm.ajouteInst(new NasmInt(null, ""));
        return null;
    }

    // TRADUCTION DES OPERANDES
    public NasmOperand visit(C3aConstant oper) {
        return new NasmConstant(oper.val);
    }

    public NasmOperand visit(C3aBooleanConstant oper) {
        return new NasmConstant(oper.val ? 1 : 0);
    }

    public NasmOperand visit(C3aLabel oper) {
        return new NasmLabel("l" + oper.number);
    }

    public NasmOperand visit(C3aTemp oper) {
        return new NasmRegister(oper.num);
    }

    public NasmOperand visit(C3aFunction oper) {
        return new NasmLabel(oper.val.getIdentif());
    }

    public NasmOperand visit(C3aVar oper) {
        TsItemVar item = oper.item;
        
        if (item.portee == this.tableGlobale) {
            NasmLabel l = new NasmLabel(item.getIdentif());
            if (oper.index != null) {
                NasmOperand index = oper.index.accept(this);
                return new NasmAddress(new NasmExpPlus(l, new NasmExpTimes((NasmExp) index, new NasmConstant(4))), NasmSize.DWORD);
            } else {
                return new NasmAddress(l, NasmSize.DWORD);
            }
        } else if (item.isParam) {
            int offset = 8 + 4 * this.currentFct.getNbArgs() - item.adresse;
            return new NasmAddress(new NasmExpPlus(ebp, new NasmConstant(offset)), NasmSize.DWORD);
        } else {
            int offset = 4 + item.adresse;
            return new NasmAddress(new NasmExpMinus(ebp, new NasmConstant(offset)), NasmSize.DWORD);
        }
    }
    
    public NasmOperand visit(C3aInst inst) {
        return null;
    }
}