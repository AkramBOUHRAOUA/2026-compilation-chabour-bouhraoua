# Compiler for the L language → x86 assembly (NASM)

A compiler for **L**, a small imperative language with French keywords (`entier`, `tantque … faire`, `si … alors`, arrays, functions, recursion), written in **Java** with the **SableCC** parser generator. It targets x86 NASM assembly.

> Compilation course project, 3rd year Computer Science degree (Licence 3), Aix-Marseille University.
> Authors: **Akram Bouhraoua** and **Redha Chabour**. The project skeleton, the test suite and the virtual machines were provided by the teaching team.

## Compilation pipeline

```
source .l
  └─► [SC]   concrete syntax tree      (SableCC grammar: src/l.cfg)
  └─► [SA]   abstract syntax tree      (src/sa)
  └─► [TS]   symbol tables             (src/ts): scopes, functions, arrays
  └─► [TYPE] type checking
  └─► [C3A]  three-address code        (src/c3a)
  └─► [NASM] pre-assembly              (src/nasm)
  └─► [FG]   control-flow graph        (src/fg)
  └─► [IG]   interference graph + register allocation (src/ig, in progress)
```

Each stage can be checked against reference outputs (`test/*-ref`). Virtual machines in `vm/` run the intermediate code (SA, C3A, pre-NASM).

## Build and test

Requires a JDK and Python 3.

```bash
cd src
make                           # generates the parser with SableCC, then compiles
java Compiler ../test/input/<program>.l
cd ../test && python3 evaluate.py
```

Programs with errors live in `test/input_err_ts` (symbol-table errors) and `test/input_err_type` (type errors). The compiler must reject them with the right error code.

## Skills

Lexical and syntax analysis, AST design with the Visitor pattern, symbol tables, type systems, intermediate representations, data-flow analysis, register allocation.
