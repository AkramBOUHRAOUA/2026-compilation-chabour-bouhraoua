package c3a;

import ts.*;
import sa.*;

public class Sa2c3a extends SaDepthFirstVisitor<C3aOperand> {
    private C3a c3a;

    public C3a getC3a() {
        return this.c3a;
    }

    public Sa2c3a(SaNode root, Ts tableGlobale) {
        c3a = new C3a();
        
        C3aTemp result = c3a.newTemp();
        C3aFunction fct = new C3aFunction(tableGlobale.getFct("main"));
        c3a.ajouteInst(new C3aInstCall(fct, result, ""));
        c3a.ajouteInst(new C3aInstStop(result, ""));
        
        try {
            root.accept(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void defaultIn(SaNode node) {}
    public void defaultOut(SaNode node) {}

    // PROGRAMME
    public C3aOperand visit(SaProg node) throws Exception {
        defaultIn(node);
        if (node.getVariables() != null) node.getVariables().accept(this);
        if (node.getFonctions() != null) node.getFonctions().accept(this);
        defaultOut(node);
        return null;
    }

    // FONCTION
    public C3aOperand visit(SaDecFonc node) throws Exception {
        defaultIn(node);
        c3a.ajouteInst(new C3aInstFBegin(node.tsItem, ""));
        if (node.getParametres() != null) node.getParametres().accept(this);
        if (node.getVariable() != null) node.getVariable().accept(this);
        if (node.getCorps() != null) node.getCorps().accept(this);
        c3a.ajouteInst(new C3aInstFEnd(""));
        defaultOut(node);
        return null;
    }

    // VARIABLES
    public C3aOperand visit(SaVarSimple node) throws Exception {
        defaultIn(node);
        C3aOperand res = new C3aVar(node.tsItem, null);
        defaultOut(node);
        return res;
    }

    public C3aOperand visit(SaVarIndicee node) throws Exception {
        defaultIn(node);
        C3aOperand indice = node.getIndice().accept(this);
        C3aOperand res = new C3aVar(node.tsItem, indice);
        defaultOut(node);
        return res;
    }

    public C3aOperand visit(SaExpVar node) throws Exception {
        defaultIn(node);
        C3aOperand res = node.getVar().accept(this);
        defaultOut(node);
        return res;
    }

    // CONSTANTES
    public C3aOperand visit(SaExpInt node) throws Exception {
        defaultIn(node);
        C3aOperand res = new C3aConstant(node.getVal());
        defaultOut(node);
        return res;
    }

    public C3aOperand visit(SaExpVrai node) throws Exception {
        defaultIn(node);
        defaultOut(node);
        return c3a.True;
    }

    public C3aOperand visit(SaExpFaux node) throws Exception {
        defaultIn(node);
        defaultOut(node);
        return c3a.False;
    }

    // OPERATIONS ARITHMETIQUES
    public C3aOperand visit(SaExpAdd node) throws Exception {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();
        c3a.ajouteInst(new C3aInstAdd(op1, op2, result, ""));
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaExpSub node) throws Exception {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();
        c3a.ajouteInst(new C3aInstSub(op1, op2, result, ""));
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaExpMult node) throws Exception {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();
        c3a.ajouteInst(new C3aInstMult(op1, op2, result, ""));
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaExpDiv node) throws Exception {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();
        c3a.ajouteInst(new C3aInstDiv(op1, op2, result, ""));
        defaultOut(node);
        return result;
    }

    // COMPARAISONS
    public C3aOperand visit(SaExpInf node) throws Exception {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();
        C3aLabel lFin = c3a.newAutoLabel();
        
        c3a.ajouteInst(new C3aInstAffect(c3a.True, result, ""));
        c3a.ajouteInst(new C3aInstJumpIfLess(op1, op2, lFin, ""));
        c3a.ajouteInst(new C3aInstAffect(c3a.False, result, ""));
        c3a.addLabelToNextInst(lFin);
        
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaExpEqual node) throws Exception {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();
        C3aLabel lFin = c3a.newAutoLabel();
        
        c3a.ajouteInst(new C3aInstAffect(c3a.True, result, ""));
        c3a.ajouteInst(new C3aInstJumpIfEqual(op1, op2, lFin, ""));
        c3a.ajouteInst(new C3aInstAffect(c3a.False, result, ""));
        c3a.addLabelToNextInst(lFin);
        
        defaultOut(node);
        return result;
    }

    // OPERATIONS LOGIQUES
    public C3aOperand visit(SaExpAnd node) throws Exception {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();
        C3aLabel lFaux = c3a.newAutoLabel();
        C3aLabel lFin = c3a.newAutoLabel();
        
        c3a.ajouteInst(new C3aInstJumpIfEqual(op1, c3a.False, lFaux, ""));
        c3a.ajouteInst(new C3aInstJumpIfEqual(op2, c3a.False, lFaux, ""));
        c3a.ajouteInst(new C3aInstAffect(c3a.True, result, ""));
        c3a.ajouteInst(new C3aInstJump(lFin, ""));
        
        c3a.addLabelToNextInst(lFaux);
        c3a.ajouteInst(new C3aInstAffect(c3a.False, result, ""));
        c3a.addLabelToNextInst(lFin);
        
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaExpOr node) throws Exception {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand op2 = node.getOp2().accept(this);
        C3aOperand result = c3a.newTemp();
        C3aLabel lVrai = c3a.newAutoLabel();
        C3aLabel lFin = c3a.newAutoLabel();
        
        c3a.ajouteInst(new C3aInstJumpIfNotEqual(op1, c3a.False, lVrai, ""));
        c3a.ajouteInst(new C3aInstJumpIfNotEqual(op2, c3a.False, lVrai, ""));
        c3a.ajouteInst(new C3aInstAffect(c3a.False, result, ""));
        c3a.ajouteInst(new C3aInstJump(lFin, ""));
        
        c3a.addLabelToNextInst(lVrai);
        c3a.ajouteInst(new C3aInstAffect(c3a.True, result, ""));
        c3a.addLabelToNextInst(lFin);
        
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaExpNot node) throws Exception {
        defaultIn(node);
        C3aOperand op1 = node.getOp1().accept(this);
        C3aOperand result = c3a.newTemp();
        C3aLabel lFaux = c3a.newAutoLabel();
        C3aLabel lFin = c3a.newAutoLabel();
        
        c3a.ajouteInst(new C3aInstJumpIfEqual(op1, c3a.False, lFaux, ""));
        c3a.ajouteInst(new C3aInstAffect(c3a.False, result, ""));
        c3a.ajouteInst(new C3aInstJump(lFin, ""));
        
        c3a.addLabelToNextInst(lFaux);
        c3a.ajouteInst(new C3aInstAffect(c3a.True, result, ""));
        c3a.addLabelToNextInst(lFin);
        
        defaultOut(node);
        return result;
    }

    // INSTRUCTIONS DE BASE
    public C3aOperand visit(SaInstAffect node) throws Exception {
        defaultIn(node);
        C3aOperand rhs = node.getRhs().accept(this);
        C3aOperand lhs = node.getLhs().accept(this);
        c3a.ajouteInst(new C3aInstAffect(rhs, lhs, ""));
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaInstEcriture node) throws Exception {
        defaultIn(node);
        C3aOperand arg = node.getArg().accept(this);
        c3a.ajouteInst(new C3aInstWrite(arg, ""));
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaExpLire node) throws Exception {
        defaultIn(node);
        C3aOperand result = c3a.newTemp();
        c3a.ajouteInst(new C3aInstRead(result, ""));
        defaultOut(node);
        return result;
    }

    public C3aOperand visit(SaInstRetour node) throws Exception {
        defaultIn(node);
        C3aOperand val = node.getVal().accept(this);
        c3a.ajouteInst(new C3aInstReturn(val, ""));
        defaultOut(node);
        return null;
    }

    // STRUCTURES DE CONTROLE
    public C3aOperand visit(SaInstSi node) throws Exception {
        defaultIn(node);
        C3aOperand test = node.getTest().accept(this);
        C3aLabel lFaux = c3a.newAutoLabel();
        
        c3a.ajouteInst(new C3aInstJumpIfEqual(test, c3a.False, lFaux, ""));
        node.getAlors().accept(this);
        
        if (node.getSinon() != null) {
            C3aLabel lFin = c3a.newAutoLabel();
            c3a.ajouteInst(new C3aInstJump(lFin, ""));
            c3a.addLabelToNextInst(lFaux);
            node.getSinon().accept(this);
            c3a.addLabelToNextInst(lFin);
        } else {
            c3a.addLabelToNextInst(lFaux);
        }
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaInstTantQue node) throws Exception {
        defaultIn(node);
        C3aLabel lBoucle = c3a.newAutoLabel();
        C3aLabel lFin = c3a.newAutoLabel();
        
        c3a.addLabelToNextInst(lBoucle);
        C3aOperand test = node.getTest().accept(this);
        c3a.ajouteInst(new C3aInstJumpIfEqual(test, c3a.False, lFin, ""));
        
        if (node.getFaire() != null) node.getFaire().accept(this);
        c3a.ajouteInst(new C3aInstJump(lBoucle, ""));
        c3a.addLabelToNextInst(lFin);
        
        defaultOut(node);
        return null;
    }

    // BLOCS ET LISTES
    public C3aOperand visit(SaInstBloc node) throws Exception {
        defaultIn(node);
        if (node.getVal() != null) node.getVal().accept(this);
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaLInst node) throws Exception {
        defaultIn(node);
        if (node.getTete() != null) node.getTete().accept(this);
        if (node.getQueue() != null) node.getQueue().accept(this);
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaLDecVar node) throws Exception {
        defaultIn(node);
        if (node.getTete() != null) node.getTete().accept(this);
        if (node.getQueue() != null) node.getQueue().accept(this);
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaLDecFonc node) throws Exception {
        defaultIn(node);
        if (node.getTete() != null) node.getTete().accept(this);
        if (node.getQueue() != null) node.getQueue().accept(this);
        defaultOut(node);
        return null;
    }

    // APPELS DE FONCTIONS ET ARGUMENTS
    public C3aOperand visit(SaLExp node) throws Exception {
        defaultIn(node);
        C3aOperand arg = node.getTete().accept(this);
        c3a.ajouteInst(new C3aInstParam(arg, ""));
        if (node.getQueue() != null) node.getQueue().accept(this);
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaAppel node) throws Exception {
        defaultIn(node);
        if (node.getArguments() != null) node.getArguments().accept(this);
        
        C3aTemp result = c3a.newTemp();
        c3a.ajouteInst(new C3aInstCall(new C3aFunction(node.tsItem), result, ""));
        
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaExpAppel node) throws Exception {
        defaultIn(node);
        if (node.getVal().getArguments() != null) node.getVal().getArguments().accept(this);
        C3aOperand result = c3a.newTemp();
        c3a.ajouteInst(new C3aInstCall(new C3aFunction(node.getVal().tsItem), result, ""));
        defaultOut(node);
        return result;
    }

    // METHODES VIDES REQUISES PAR L INTERFACE
    public C3aOperand visit(SaDecTab node) throws Exception {
        defaultIn(node);
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaExp node) throws Exception {
        defaultIn(node);
        defaultOut(node);
        return null;
    }

    public C3aOperand visit(SaDecVar node) throws Exception {
        defaultIn(node);
        defaultOut(node);
        return null;
    }
}