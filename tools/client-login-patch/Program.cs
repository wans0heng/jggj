using Mono.Cecil;
using Mono.Cecil.Cil;
using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;

if (args.Length < 3)
{
    Console.Error.WriteLine("usage: PatchIlProject input.dll helper.dll output.dll [reference-assemblies-dir]");
    return 2;
}

var resolver = new DefaultAssemblyResolver();
if (args.Length >= 4 && Directory.Exists(args[3]))
    resolver.AddSearchDirectory(args[3]);
using var target = ModuleDefinition.ReadModule(args[0], new ReaderParameters {
    InMemory = true, ReadWrite = false, AssemblyResolver = resolver
});
using var helper = ModuleDefinition.ReadModule(args[1], new ReaderParameters { InMemory = true, ReadWrite = false });

var sourceType = helper.Types.Single(t => t.FullName == "GOEGame.Login.Rod269PasswordLoginPatch");
var targetType = target.Types.SingleOrDefault(t => t.FullName == "GOEGame.Login.Rod269PasswordLoginPatch");
if (targetType == null)
{
    targetType = new TypeDefinition("GOEGame.Login", "Rod269PasswordLoginPatch",
        TypeAttributes.Public | TypeAttributes.Abstract | TypeAttributes.Sealed | TypeAttributes.BeforeFieldInit,
        target.TypeSystem.Object);
    target.Types.Add(targetType);
}

var fieldMap = new Dictionary<FieldDefinition, FieldDefinition>();
foreach (var sourceField in sourceType.Fields)
{
    var field = targetType.Fields.SingleOrDefault(f => f.Name == sourceField.Name);
    if (field == null)
    {
        field = new FieldDefinition(sourceField.Name, sourceField.Attributes,
            target.ImportReference(sourceField.FieldType));
        targetType.Fields.Add(field);
    }
    fieldMap[sourceField] = field;
}

var methodMap = new Dictionary<MethodDefinition, MethodDefinition>();
foreach (var sourceMethod in sourceType.Methods)
{
    var method = targetType.Methods.SingleOrDefault(m => m.Name == sourceMethod.Name &&
        m.Parameters.Count == sourceMethod.Parameters.Count);
    if (method == null)
    {
        method = new MethodDefinition(sourceMethod.Name, sourceMethod.Attributes,
            target.ImportReference(sourceMethod.ReturnType))
        {
            ImplAttributes = sourceMethod.ImplAttributes,
            CallingConvention = sourceMethod.CallingConvention,
            HasThis = sourceMethod.HasThis,
            ExplicitThis = sourceMethod.ExplicitThis
        };
        foreach (var parameter in sourceMethod.Parameters)
            method.Parameters.Add(new ParameterDefinition(parameter.Name, parameter.Attributes,
                target.ImportReference(parameter.ParameterType)));
        targetType.Methods.Add(method);
    }
    methodMap[sourceMethod] = method;
}

foreach (var pair in methodMap)
    CopyBody(pair.Key, pair.Value, target, methodMap, fieldMap);

var loginType = target.Types.Single(t => t.FullName == "GOEGame.Login.UI_LoginAccount");
var initMethod = loginType.Methods.Single(m => m.Name == "OnInit" && m.Parameters.Count == 0);
var clickMethod = loginType.Methods.Single(m => m.Name == "OnClickEnterBtn" && m.Parameters.Count == 1);
var probe = targetType.Methods.Single(m => m.Name == "Probe" && m.Parameters.Count == 1);
var handler = targetType.Methods.Single(m => m.Name == "OnLoginSubmit" && m.Parameters.Count == 1);

// Mark both lifecycle and the actual button callback. This distinguishes an
// outdated/unreplaced ILProject from a different callback path on the device.
var initIl = initMethod.Body.GetILProcessor();
var first = initMethod.Body.Instructions.First();
initIl.InsertBefore(first, Instruction.Create(OpCodes.Ldstr, "UI_LoginAccount.OnInit"));
initIl.InsertBefore(first, Instruction.Create(OpCodes.Call, probe));

clickMethod.Body = new MethodBody(clickMethod) { InitLocals = false, MaxStackSize = 1 };
var il = clickMethod.Body.GetILProcessor();
il.Append(Instruction.Create(OpCodes.Ldstr, "UI_LoginAccount.OnClickEnterBtn"));
il.Append(Instruction.Create(OpCodes.Call, probe));
il.Append(Instruction.Create(OpCodes.Ldarg_1));
il.Append(Instruction.Create(OpCodes.Call, handler));
il.Append(Instruction.Create(OpCodes.Ret));

target.Write(args[2]);
Console.WriteLine("Patched GOEGame.Login.UI_LoginAccount.OnClickEnterBtn -> Rod269PasswordLoginPatch.OnLoginSubmit");
Console.WriteLine("Imported helper methods: " + methodMap.Count);
return 0;

static void CopyBody(MethodDefinition source, MethodDefinition destination, ModuleDefinition target,
    Dictionary<MethodDefinition, MethodDefinition> methodMap,
    Dictionary<FieldDefinition, FieldDefinition> fieldMap)
{
    if (!source.HasBody) return;
    var sourceBody = source.Body;
    var body = new MethodBody(destination)
    {
        InitLocals = sourceBody.InitLocals,
        MaxStackSize = sourceBody.MaxStackSize
    };
    destination.Body = body;

    var variableMap = new Dictionary<VariableDefinition, VariableDefinition>();
    foreach (var variable in sourceBody.Variables)
    {
        var copy = new VariableDefinition(target.ImportReference(variable.VariableType));
        body.Variables.Add(copy);
        variableMap[variable] = copy;
    }

    var instructionMap = new Dictionary<Instruction, Instruction>();
    foreach (var instruction in sourceBody.Instructions)
    {
        var copy = CreateInstruction(instruction, target, methodMap, fieldMap, variableMap,
            destination.Parameters, instructionMap, source.DeclaringType, target.Types.Single(t => t.FullName == "GOEGame.Login.Rod269PasswordLoginPatch"));
        body.Instructions.Add(copy);
        instructionMap[instruction] = copy;
    }

    foreach (var sourceInstruction in sourceBody.Instructions)
    {
        var copied = instructionMap[sourceInstruction];
        if (sourceInstruction.Operand is Instruction targetInstruction)
            copied.Operand = instructionMap[targetInstruction];
        else if (sourceInstruction.Operand is Instruction[] targets)
            copied.Operand = targets.Select(t => instructionMap[t]).ToArray();
    }

    foreach (var handler in sourceBody.ExceptionHandlers)
    {
        body.ExceptionHandlers.Add(new ExceptionHandler(handler.HandlerType)
        {
            CatchType = handler.CatchType == null ? null : target.ImportReference(handler.CatchType),
            TryStart = handler.TryStart == null ? null : instructionMap[handler.TryStart],
            TryEnd = handler.TryEnd == null ? null : instructionMap[handler.TryEnd],
            HandlerStart = handler.HandlerStart == null ? null : instructionMap[handler.HandlerStart],
            HandlerEnd = handler.HandlerEnd == null ? null : instructionMap[handler.HandlerEnd],
            FilterStart = handler.FilterStart == null ? null : instructionMap[handler.FilterStart]
        });
    }
}

static Instruction CreateInstruction(Instruction instruction, ModuleDefinition target,
    Dictionary<MethodDefinition, MethodDefinition> methodMap,
    Dictionary<FieldDefinition, FieldDefinition> fieldMap,
    Dictionary<VariableDefinition, VariableDefinition> variableMap,
    Mono.Collections.Generic.Collection<ParameterDefinition> parameters,
    Dictionary<Instruction, Instruction> instructionMap,
    TypeDefinition sourceHelperType,
    TypeDefinition targetHelperType)
{
    var op = instruction.OpCode;
    var operand = instruction.Operand;
    if (operand == null) return Instruction.Create(op);
    if (operand is string s) return Instruction.Create(op, s);
    if (operand is sbyte sb) return Instruction.Create(op, sb);
    if (operand is byte b) return Instruction.Create(op, b);
    if (operand is int i) return Instruction.Create(op, i);
    if (operand is long l) return Instruction.Create(op, l);
    if (operand is float f) return Instruction.Create(op, f);
    if (operand is double d) return Instruction.Create(op, d);
    if (operand is ParameterDefinition p) return Instruction.Create(op, parameters[p.Index]);
    if (operand is VariableDefinition v) return Instruction.Create(op, variableMap[v]);
    if (operand is MethodDefinition md && methodMap.TryGetValue(md, out var mappedMethod))
        return Instruction.Create(op, mappedMethod);
    if (operand is MethodReference mr && mr.DeclaringType.FullName == sourceHelperType.FullName)
    {
        var local = methodMap.Values.Single(m => m.Name == mr.Name && m.Parameters.Count == mr.Parameters.Count);
        return Instruction.Create(op, local);
    }
    if (operand is MethodReference externalMethod) return Instruction.Create(op, target.ImportReference(externalMethod));
    if (operand is FieldDefinition fd && fieldMap.TryGetValue(fd, out var mappedField))
        return Instruction.Create(op, mappedField);
    if (operand is FieldReference fr && fr.DeclaringType.FullName == sourceHelperType.FullName)
    {
        var local = fieldMap.Values.Single(f => f.Name == fr.Name);
        return Instruction.Create(op, local);
    }
    if (operand is FieldReference externalField) return Instruction.Create(op, target.ImportReference(externalField));
    if (operand is TypeReference tr && tr.FullName == sourceHelperType.FullName)
        return Instruction.Create(op, targetHelperType);
    if (operand is TypeReference externalType) return Instruction.Create(op, target.ImportReference(externalType));
    if (operand is Instruction) return Instruction.Create(op, Instruction.Create(OpCodes.Nop));
    if (operand is Instruction[]) return Instruction.Create(op, Array.Empty<Instruction>());
    throw new NotSupportedException("Unsupported IL operand " + operand.GetType().FullName + " in " + instruction);
}

// Keep the combined client patch workflow in sync with server release branches.
