package com.zb.kl.busi.twinArrange.functions;

import org.mozilla.javascript.ConsString;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.NativeArray;
import org.mozilla.javascript.NativeJavaObject;
import org.mozilla.javascript.NativeObject;
import org.mozilla.javascript.ScriptRuntime;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.xmlimpl.XMLLibImpl;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

public final class DSLConverter {

  private DSLConverter() {
  }

  /**
   * conver the js object to java object
   *
   */
  public static Object convert(Object result, Scriptable scope) throws Exception {

    if (null == result) {

      return result;
    }

    if (result instanceof ConsString) {

      return ((ConsString) result).toString();
    }

    if (result instanceof NativeJavaObject) {

      result = Context.jsToJava(result, Object.class);

//      if (result instanceof BaseEntity) {
//
//        throw new InvalidRequestException("Invalid Reference to Dt Entity", RESTAPIConstants.StatusCode.STATUS_FORBIDDEN);
//      }
//
//      if (result.getClass().getName().startsWith("org.mozilla.javascript.gen")) {
//
//        throw new InvalidRequestException("Invalid Reference to Function", RESTAPIConstants.StatusCode.STATUS_FORBIDDEN);
//      }
//
//      if (result instanceof BaseFunction) {
//
//        throw new InvalidRequestException("Invalid Reference to Function", RESTAPIConstants.StatusCode.STATUS_FORBIDDEN);
//      }
//
//      if (result instanceof VirtualFunction) {
//
//        throw new InvalidRequestException("Invalid Reference to Function", RESTAPIConstants.StatusCode.STATUS_FORBIDDEN);
//      }
//
//      if (result instanceof VirtualEventFunction) {
//
//        throw new InvalidRequestException("Invalid Reference to Function", RESTAPIConstants.StatusCode.STATUS_FORBIDDEN);
//      }

      return result;

    } else {

      if (result instanceof NativeObject) {

        return ValueConverter.nativeObjectToJSON((NativeObject) result, scope);
      }

      if (result instanceof NativeArray) {

        return ValueConverter.nativeArrayToJSON((NativeArray) result, scope);
      }

//      if (result instanceof DtDataSetAdapter) {
//
//        return ((DtDataSetAdapter) result).getDataSet();
//      }

      if (result.getClass().getName().endsWith("NativeDate")) {

        return new Long(new Double(ScriptRuntime.toNumber(result)).longValue());
      }

      if (result.getClass().getName().endsWith("XML")) {
        final Node node = XMLLibImpl.toDomNode(result);
//        final Document doc = XMLUtilities.createDocument();
        final Document doc = null;
        doc.appendChild(doc.importNode(node, true));
        return doc;
      }
      return result;
    }
  }

  public static void convertValues(Object[] values, Scriptable scope) throws Exception {

    if (values != null) {

      for (int nValues = values.length, i = 0; i < nValues; ++i) {

        values[i] = convert(values[i], scope);
      }
    }
  }

}
