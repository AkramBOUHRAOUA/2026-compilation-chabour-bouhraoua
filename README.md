# Compiler for the L language

A compiler for L, a small imperative language with French keywords (`entier`, `tantque ... faire`, `si ... alors`, arrays, functions, recursion). It's written in Java with the SableCC parser generator and produces x86 assembly for NASM.

Redha Chabour and I wrote it for the compilers course in our third year at Aix-Marseille University. The teaching team gave us the project skeleton, the test suite and the virtual machines used to check each stage; the compiler stages themselves are ours.

## The stages

A program goes through these steps, each one in its own folder:

```
source .l
  -> concrete syntax tree    SableCC grammar in src/l.cfg
  -> abstract syntax tree    src/sa
  -> symbol tables           src/ts   (scopes, functions, arrays)
  -> type checking
  -> three-address code      src/c3a
  -> pre-assembly            src/nasm
  -> control-flow graph      src/fg
  -> interference graph      src/ig   (register allocation, not finished)
```

Every stage can be compared with reference outputs in `test/*-ref`, and the virtual machines in `vm/` can run the intermediate code (the AST, the three-address code and the pre-assembly), which made debugging a lot easier.

## Building and testing

You need a JDK and Python 3.

```bash
cd src
make                                  # generates the parser with SableCC, then compiles
java Compiler ../test/input/<program>.l
cd ../test && python3 evaluate.py
```

`test/input_err_ts` and `test/input_err_type` hold programs with symbol-table and type errors. The compiler has to reject each of them with the right error code.
