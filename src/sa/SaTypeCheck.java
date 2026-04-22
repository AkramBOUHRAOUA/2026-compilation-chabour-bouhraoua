package sa;
import util.Type;
import util.Error;
import ts.*;

public class SaTypeCheck extends SaDepthFirstVisitor <Void> {
    private TsItemFct fonctionCourante;

    public SaTypeCheck(SaNode root) {
        try {
            root.accept(this);
        } catch(ErrorException e) {
            System.err.print("ERREUR DE TYPAGE : ");
            System.err.println(e.getMessage());
            System.exit(e.getCode());
        } catch(Exception e) {}
    }

    public void defaultIn(SaNode node) {}
    public void defaultOut(SaNode node) {}

    @Override
    public Void visit(SaDecFonc node) throws Exception {
        defaultIn(node);
        this.fonctionCourante = node.tsItem;
        if(node.getParametres() != null) node.getParametres().accept(this);
        if(node.getVariable() != null) node.getVariable().accept(this);
        if(node.getCorps() != null) node.getCorps().accept(this);
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaExpAdd node) throws Exception {
        defaultIn(node);
        node.getOp1().accept(this);
        node.getOp2().accept(this);
        if(!Type.checkCompatibility(node.getOp1().getType(), Type.ENTIER) ||
           !Type.checkCompatibility(node.getOp2().getType(), Type.ENTIER))
            throw new ErrorException(Error.TYPE, "exp addition");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaExpSub node) throws Exception {
        defaultIn(node);
        node.getOp1().accept(this);
        node.getOp2().accept(this);
        if(!Type.checkCompatibility(node.getOp1().getType(), Type.ENTIER) ||
           !Type.checkCompatibility(node.getOp2().getType(), Type.ENTIER))
            throw new ErrorException(Error.TYPE, "exp soustraction");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaExpMult node) throws Exception {
        defaultIn(node);
        node.getOp1().accept(this);
        node.getOp2().accept(this);
        if(!Type.checkCompatibility(node.getOp1().getType(), Type.ENTIER) ||
           !Type.checkCompatibility(node.getOp2().getType(), Type.ENTIER))
            throw new ErrorException(Error.TYPE, "exp multiplication");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaExpDiv node) throws Exception {
        defaultIn(node);
        node.getOp1().accept(this);
        node.getOp2().accept(this);
        if(!Type.checkCompatibility(node.getOp1().getType(), Type.ENTIER) ||
           !Type.checkCompatibility(node.getOp2().getType(), Type.ENTIER))
            throw new ErrorException(Error.TYPE, "exp division");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaExpInf node) throws Exception {
        defaultIn(node);
        node.getOp1().accept(this);
        node.getOp2().accept(this);
        if(!Type.checkCompatibility(node.getOp1().getType(), Type.ENTIER) ||
           !Type.checkCompatibility(node.getOp2().getType(), Type.ENTIER))
            throw new ErrorException(Error.TYPE, "exp inferieur");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaExpEqual node) throws Exception {
        defaultIn(node);
        node.getOp1().accept(this);
        node.getOp2().accept(this);
        if(!Type.checkCompatibility(node.getOp1().getType(), node.getOp2().getType()))
            throw new ErrorException(Error.TYPE, "exp egalite");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaExpAnd node) throws Exception {
        defaultIn(node);
        node.getOp1().accept(this);
        node.getOp2().accept(this);
        if(!Type.checkCompatibility(node.getOp1().getType(), Type.BOOL) ||
           !Type.checkCompatibility(node.getOp2().getType(), Type.BOOL))
            throw new ErrorException(Error.TYPE, "exp et");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaExpOr node) throws Exception {
        defaultIn(node);
        node.getOp1().accept(this);
        node.getOp2().accept(this);
        if(!Type.checkCompatibility(node.getOp1().getType(), Type.BOOL) ||
           !Type.checkCompatibility(node.getOp2().getType(), Type.BOOL))
            throw new ErrorException(Error.TYPE, "exp ou");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaExpNot node) throws Exception {
        defaultIn(node);
        node.getOp1().accept(this);
        if(!Type.checkCompatibility(node.getOp1().getType(), Type.BOOL))
            throw new ErrorException(Error.TYPE, "exp not");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaInstSi node) throws Exception {
        defaultIn(node);
        node.getTest().accept(this);
        if(!Type.checkCompatibility(node.getTest().getType(), Type.BOOL))
            throw new ErrorException(Error.TYPE, "condition si");
        node.getAlors().accept(this);
        if(node.getSinon() != null) node.getSinon().accept(this);
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaInstTantQue node) throws Exception {
        defaultIn(node);
        node.getTest().accept(this);
        if(!Type.checkCompatibility(node.getTest().getType(), Type.BOOL))
            throw new ErrorException(Error.TYPE, "condition tantque");
        node.getFaire().accept(this);
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaInstAffect node) throws Exception {
        defaultIn(node);
        node.getLhs().accept(this);
        node.getRhs().accept(this);
        
        Type typeLhs = (node.getLhs() instanceof SaVarSimple) ? 
                       ((SaVarSimple) node.getLhs()).tsItem.type : 
                       ((SaVarIndicee) node.getLhs()).tsItem.type;
                       
        if(!Type.checkCompatibility(typeLhs, node.getRhs().getType()))
            throw new ErrorException(Error.TYPE, "affectation");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaInstRetour node) throws Exception {
        defaultIn(node);
        node.getVal().accept(this);
        if(!Type.checkCompatibility(node.getVal().getType(), this.fonctionCourante.getTypeRetour()))
            throw new ErrorException(Error.TYPE, "type de retour");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaVarIndicee node) throws Exception {
        defaultIn(node);
        node.getIndice().accept(this);
        if(!Type.checkCompatibility(node.getIndice().getType(), Type.ENTIER))
            throw new ErrorException(Error.TYPE, "indice tableau");
        defaultOut(node);
        return null;
    }

    @Override
    public Void visit(SaAppel node) throws Exception {
        defaultIn(node);
        if(node.getArguments() != null) node.getArguments().accept(this);
        
        if(node.tsItem == null) {
            if(node.getNom().equals("ecrire") && node.getArguments() != null) {
                if(!Type.checkCompatibility(node.getArguments().getTete().getType(), Type.ENTIER))
                    throw new ErrorException(Error.TYPE, "argument ecrire");
            }
        } else {
            SaLExp args = node.getArguments();
            SaLDecVar params = node.tsItem.saDecFonc.getParametres();
            while(args != null && params != null) {
                if(!Type.checkCompatibility(args.getTete().getType(), params.getTete().getType()))
                    throw new ErrorException(Error.TYPE, "argument fonction");
                args = args.getQueue();
                params = params.getQueue();
            }
        }
        defaultOut(node);
        return null;
    }
}