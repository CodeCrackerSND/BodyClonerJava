/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package maingui;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import static java.nio.file.StandardCopyOption.*;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.objectweb.asm.*;

import org.objectweb.asm.tree.*;

public class ClassNodeTest implements Opcodes {

  static  InsnList methodInstructions;
  static  String source_class = "";
  static  String destination_class = "";
  
  static  String source_methodname = "";
  static  String destination_methodname = "";
  
static  javax.swing.JFrame mainframe = null;
  
  public static void DoIt() throws Exception{

     InputStream in1_src=new FileInputStream(source_class);
     ClassReader cr1_src = new ClassReader(in1_src);
     ClassNode cn1_src = new ClassNode();
     cr1_src.accept(cn1_src,0);

   InputStream in2_dest=new FileInputStream(destination_class);
   ClassNode cn2_dest = new ClassNode();
   cr1_src = new ClassReader(in2_dest);
   cr1_src.accept(cn2_dest,0);
     
   //cr1.accept(cn1,0);
   //InputStream in2=new FileInputStream("D:\\StringCompare.class");
   //ClassNode cn2 = new ClassNode();
   //cn2.accept(cn1);
   //cr1 = new ClassReader(in2);
   // cr1.accept(cn2,0);

    List<String> signatures = new ArrayList<String>();
    String method_signature = "";
    Iterator<MethodNode> i = cn1_src.methods.iterator ();
    MethodNode source_method = null;
        while(i.hasNext ()){
            MethodNode mn = i.next ();
            if(mn.name.equals(source_methodname)){
            ///source_method = mn;
            //methodInstructions = mn.instructions;
            //break;
            signatures.add(mn.desc);
            }

        }
        
        //signatures.add(signatures.get(0));
        if (signatures.size()>1)
        {
        SignatureChooser signchooser = new SignatureChooser(mainframe,true);
        signchooser.SetTitleFromStr("Choose a signature for source method: "+ source_methodname);
        signchooser.PopulateCombo(signatures);
        signchooser.setVisible(true);
        method_signature = SignatureChooser.ChoosedSignature;
        }
        else
        {
        method_signature = signatures.get(0);
        }
        
    i = cn1_src.methods.iterator ();
    source_method = null;
        while(i.hasNext ()){
            MethodNode mn = i.next ();
            if(mn.name.equals(source_methodname)&&
               mn.desc.equals(method_signature)){
            source_method = mn;
            //methodInstructions = mn.instructions;
            break;
            //signatures.add(mn.desc);
            }

        }
        
    signatures = new ArrayList<String>();
    method_signature = "";
       Iterator<MethodNode> i2 = cn2_dest.methods.iterator ();
        while(i2.hasNext ()){
            MethodNode mn2 = i2.next ();
            if(mn2.name.equals(destination_methodname)){
            ///source_method = mn;
            //methodInstructions = mn.instructions;
            //break;
            signatures.add(mn2.desc);
            }
 
        }
        
        //signatures.add(signatures.get(0));
        if (signatures.size()>1)
        {
        SignatureChooser signchooser = new SignatureChooser(mainframe,true);
        signchooser.SetTitleFromStr("Choose a signature for destination method: "+ destination_methodname);
        signchooser.PopulateCombo(signatures);
        signchooser.setVisible(true);
        method_signature = SignatureChooser.ChoosedSignature;
        }
        else
        {
        method_signature = signatures.get(0);
        }
        
   i2 = cn2_dest.methods.iterator ();
        while(i2.hasNext ()){
            MethodNode mn2 = i2.next ();
            if(mn2.name.equals(destination_methodname)&&mn2.desc.equals(method_signature)){
                /*System.out.println(mn2.name);

                mn2.visitCode();
                InsnList i1 = new InsnList();
                i1.add(new VarInsnNode(ALOAD, 0));
                mn2.instructions.insert(i1);
                mn2.visitEnd();
                */
                
                mn2.localVariables.clear();
                for (LocalVariableNode variable : source_method.localVariables)
                mn2.localVariables.add(variable);
                

                
                
                mn2.visitCode();
                mn2.instructions.clear();
                mn2.instructions.insert(cloneInstructions(source_method.instructions));
                mn2.visitEnd();
                
                mn2.tryCatchBlocks.clear();
                for (TryCatchBlockNode trycatch : source_method.tryCatchBlocks)
                {
                try
                {
                int startindex = source_method.instructions.indexOf(trycatch.start);
                int endindex = source_method.instructions.indexOf(trycatch.end);
                int handlerindex = source_method.instructions.indexOf(trycatch.handler);
                LabelNode start = (LabelNode)mn2.instructions.get(startindex);
                LabelNode end = (LabelNode)mn2.instructions.get(endindex);
                LabelNode handler = (LabelNode)mn2.instructions.get(handlerindex);
                TryCatchBlockNode newtryCatch = new TryCatchBlockNode(start,end,handler,trycatch.type);
                mn2.tryCatchBlocks.add(newtryCatch);
                
                }
                catch(Exception exc)
                {
                
                }
                }
                
            }

        }
        try
        {
String backfilename = destination_class.replace(".class", ".bak");
Path source_p = Paths.get(destination_class);
Path destination_p = Paths.get(backfilename);
CopyOption[] options = new CopyOption[] { COPY_ATTRIBUTES, REPLACE_EXISTING };
Files.copy(source_p, destination_p, options);
        }
        catch(Exception exc)
        {
        
        }

        ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS|ClassWriter.COMPUTE_FRAMES);
        cn2_dest.accept(cw);//cr1.accept(cw, 0);
        DataOutputStream dout=new DataOutputStream(new FileOutputStream(new File(destination_class)));
        dout.write(cw.toByteArray());
        dout.flush();
        dout.close();

}


public static InsnList cloneInstructions (final InsnList insnList) {
    //
    // To clone an instruction list, we have to clone the labels and
    // use the cloned labels to clone the individual instructions.
    //
    return __cloneInstructions (insnList, __createReplacementLabelMap (insnList));
}

private static Map <LabelNode, LabelNode> __createReplacementLabelMap (
        final InsnList insnList
    ) {
        //
        // Clone all the labels and key them to the original label.
        // LB: Consider using an instruction filter.
        //
        final Map <LabelNode, LabelNode> result = new HashMap <LabelNode, LabelNode> ();
        for (final AbstractInsnNode insn : selectAll (insnList)) {
            if (insn instanceof LabelNode) {
                final LabelNode clone = new LabelNode (new Label ());
                final LabelNode original = (LabelNode) insn;
                result.put (original, clone);
            }
        }

        return result;
    }

private static InsnList __cloneInstructions (
        final InsnList insnList,
        final Map <LabelNode, LabelNode> replacementLabels
    ) {
        //
        // Clone individual instructions using the clone label map.
        // LB: This is typical map-reduce
        //
        final InsnList result = new InsnList ();
        for (final AbstractInsnNode insn : selectAll (insnList)) {
            result.add (insn.clone (replacementLabels));
        }

        return result;
    }



    public static Iterable <AbstractInsnNode> selectAll (final InsnList list) {
        return new Iterable <AbstractInsnNode> () {
            @Override
            public Iterator <AbstractInsnNode> iterator () {
                return list.iterator ();
            }
        };
    }


}

