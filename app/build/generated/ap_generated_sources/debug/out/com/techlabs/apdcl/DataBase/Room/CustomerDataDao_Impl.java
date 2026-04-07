package com.techlabs.apdcl.DataBase.Room;

import androidx.annotation.NonNull;
import androidx.room.EntityInsertAdapter;
import androidx.room.RoomDatabase;
import androidx.room.util.DBUtil;
import androidx.room.util.SQLiteStatementUtil;
import androidx.sqlite.SQLiteStatement;
import com.google.gson.JsonObject;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation", "removal"})
public final class CustomerDataDao_Impl implements CustomerDataDao {
  private final RoomDatabase __db;

  private final EntityInsertAdapter<CustomerData> __insertAdapterOfCustomerData;

  public CustomerDataDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertAdapterOfCustomerData = new EntityInsertAdapter<CustomerData>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `ConsumerDetails` (`id`,`phaseType`,`phase`,`customerNumber`,`customerType`,`status`,`phaseObject`,`actualKWObject`,`actualPfObject`,`connKVAObject`,`custNoObject`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement, final CustomerData entity) {
        statement.bindLong(1, entity.id);
        if (entity.phaseType == null) {
          statement.bindNull(2);
        } else {
          statement.bindText(2, entity.phaseType);
        }
        statement.bindLong(3, entity.phase);
        if (entity.customerNumber == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.customerNumber);
        }
        if (entity.customerType == null) {
          statement.bindNull(5);
        } else {
          statement.bindText(5, entity.customerType);
        }
        statement.bindLong(6, entity.status);
        final String _tmp = JsonDBConverter.fromJsonObject(entity.phaseObject);
        if (_tmp == null) {
          statement.bindNull(7);
        } else {
          statement.bindText(7, _tmp);
        }
        final String _tmp_1 = JsonDBConverter.fromJsonObject(entity.actualKWObject);
        if (_tmp_1 == null) {
          statement.bindNull(8);
        } else {
          statement.bindText(8, _tmp_1);
        }
        final String _tmp_2 = JsonDBConverter.fromJsonObject(entity.actualPfObject);
        if (_tmp_2 == null) {
          statement.bindNull(9);
        } else {
          statement.bindText(9, _tmp_2);
        }
        final String _tmp_3 = JsonDBConverter.fromJsonObject(entity.connKVAObject);
        if (_tmp_3 == null) {
          statement.bindNull(10);
        } else {
          statement.bindText(10, _tmp_3);
        }
        final String _tmp_4 = JsonDBConverter.fromJsonObject(entity.custNoObject);
        if (_tmp_4 == null) {
          statement.bindNull(11);
        } else {
          statement.bindText(11, _tmp_4);
        }
      }
    };
  }

  @Override
  public void insert(final CustomerData data) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __insertAdapterOfCustomerData.insert(_connection, data);
      return null;
    });
  }

  @Override
  public void insertAll(final List<CustomerData> list) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __insertAdapterOfCustomerData.insert(_connection, list);
      return null;
    });
  }

  @Override
  public List<CustomerData> getByCustomerNumber(final String customerNumber) {
    final String _sql = "    SELECT * FROM ConsumerDetails\n"
            + "    WHERE customerNumber = ?\n"
            + "    ORDER BY phase\n";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        int _argIndex = 1;
        if (customerNumber == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, customerNumber);
        }
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfPhaseType = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "phaseType");
        final int _columnIndexOfPhase = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "phase");
        final int _columnIndexOfCustomerNumber = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "customerNumber");
        final int _columnIndexOfCustomerType = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "customerType");
        final int _columnIndexOfStatus = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "status");
        final int _columnIndexOfPhaseObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "phaseObject");
        final int _columnIndexOfActualKWObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "actualKWObject");
        final int _columnIndexOfActualPfObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "actualPfObject");
        final int _columnIndexOfConnKVAObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "connKVAObject");
        final int _columnIndexOfCustNoObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "custNoObject");
        final List<CustomerData> _result = new ArrayList<CustomerData>();
        while (_stmt.step()) {
          final CustomerData _item;
          final String _tmpPhaseType;
          if (_stmt.isNull(_columnIndexOfPhaseType)) {
            _tmpPhaseType = null;
          } else {
            _tmpPhaseType = _stmt.getText(_columnIndexOfPhaseType);
          }
          final int _tmpPhase;
          _tmpPhase = (int) (_stmt.getLong(_columnIndexOfPhase));
          final String _tmpCustomerNumber;
          if (_stmt.isNull(_columnIndexOfCustomerNumber)) {
            _tmpCustomerNumber = null;
          } else {
            _tmpCustomerNumber = _stmt.getText(_columnIndexOfCustomerNumber);
          }
          final String _tmpCustomerType;
          if (_stmt.isNull(_columnIndexOfCustomerType)) {
            _tmpCustomerType = null;
          } else {
            _tmpCustomerType = _stmt.getText(_columnIndexOfCustomerType);
          }
          final int _tmpStatus;
          _tmpStatus = (int) (_stmt.getLong(_columnIndexOfStatus));
          final JsonObject _tmpPhaseObject;
          final String _tmp;
          if (_stmt.isNull(_columnIndexOfPhaseObject)) {
            _tmp = null;
          } else {
            _tmp = _stmt.getText(_columnIndexOfPhaseObject);
          }
          _tmpPhaseObject = JsonDBConverter.toJsonObject(_tmp);
          final JsonObject _tmpActualKWObject;
          final String _tmp_1;
          if (_stmt.isNull(_columnIndexOfActualKWObject)) {
            _tmp_1 = null;
          } else {
            _tmp_1 = _stmt.getText(_columnIndexOfActualKWObject);
          }
          _tmpActualKWObject = JsonDBConverter.toJsonObject(_tmp_1);
          final JsonObject _tmpActualPfObject;
          final String _tmp_2;
          if (_stmt.isNull(_columnIndexOfActualPfObject)) {
            _tmp_2 = null;
          } else {
            _tmp_2 = _stmt.getText(_columnIndexOfActualPfObject);
          }
          _tmpActualPfObject = JsonDBConverter.toJsonObject(_tmp_2);
          final JsonObject _tmpConnKVAObject;
          final String _tmp_3;
          if (_stmt.isNull(_columnIndexOfConnKVAObject)) {
            _tmp_3 = null;
          } else {
            _tmp_3 = _stmt.getText(_columnIndexOfConnKVAObject);
          }
          _tmpConnKVAObject = JsonDBConverter.toJsonObject(_tmp_3);
          final JsonObject _tmpCustNoObject;
          final String _tmp_4;
          if (_stmt.isNull(_columnIndexOfCustNoObject)) {
            _tmp_4 = null;
          } else {
            _tmp_4 = _stmt.getText(_columnIndexOfCustNoObject);
          }
          _tmpCustNoObject = JsonDBConverter.toJsonObject(_tmp_4);
          _item = new CustomerData(_tmpPhaseType,_tmpPhase,_tmpCustomerNumber,_tmpCustomerType,_tmpStatus,_tmpPhaseObject,_tmpActualKWObject,_tmpActualPfObject,_tmpConnKVAObject,_tmpCustNoObject);
          _item.id = (int) (_stmt.getLong(_columnIndexOfId));
          _result.add(_item);
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public List<CustomerData> getAll() {
    final String _sql = "SELECT * FROM ConsumerDetails ORDER BY customerNumber, phase";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfPhaseType = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "phaseType");
        final int _columnIndexOfPhase = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "phase");
        final int _columnIndexOfCustomerNumber = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "customerNumber");
        final int _columnIndexOfCustomerType = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "customerType");
        final int _columnIndexOfStatus = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "status");
        final int _columnIndexOfPhaseObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "phaseObject");
        final int _columnIndexOfActualKWObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "actualKWObject");
        final int _columnIndexOfActualPfObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "actualPfObject");
        final int _columnIndexOfConnKVAObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "connKVAObject");
        final int _columnIndexOfCustNoObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "custNoObject");
        final List<CustomerData> _result = new ArrayList<CustomerData>();
        while (_stmt.step()) {
          final CustomerData _item;
          final String _tmpPhaseType;
          if (_stmt.isNull(_columnIndexOfPhaseType)) {
            _tmpPhaseType = null;
          } else {
            _tmpPhaseType = _stmt.getText(_columnIndexOfPhaseType);
          }
          final int _tmpPhase;
          _tmpPhase = (int) (_stmt.getLong(_columnIndexOfPhase));
          final String _tmpCustomerNumber;
          if (_stmt.isNull(_columnIndexOfCustomerNumber)) {
            _tmpCustomerNumber = null;
          } else {
            _tmpCustomerNumber = _stmt.getText(_columnIndexOfCustomerNumber);
          }
          final String _tmpCustomerType;
          if (_stmt.isNull(_columnIndexOfCustomerType)) {
            _tmpCustomerType = null;
          } else {
            _tmpCustomerType = _stmt.getText(_columnIndexOfCustomerType);
          }
          final int _tmpStatus;
          _tmpStatus = (int) (_stmt.getLong(_columnIndexOfStatus));
          final JsonObject _tmpPhaseObject;
          final String _tmp;
          if (_stmt.isNull(_columnIndexOfPhaseObject)) {
            _tmp = null;
          } else {
            _tmp = _stmt.getText(_columnIndexOfPhaseObject);
          }
          _tmpPhaseObject = JsonDBConverter.toJsonObject(_tmp);
          final JsonObject _tmpActualKWObject;
          final String _tmp_1;
          if (_stmt.isNull(_columnIndexOfActualKWObject)) {
            _tmp_1 = null;
          } else {
            _tmp_1 = _stmt.getText(_columnIndexOfActualKWObject);
          }
          _tmpActualKWObject = JsonDBConverter.toJsonObject(_tmp_1);
          final JsonObject _tmpActualPfObject;
          final String _tmp_2;
          if (_stmt.isNull(_columnIndexOfActualPfObject)) {
            _tmp_2 = null;
          } else {
            _tmp_2 = _stmt.getText(_columnIndexOfActualPfObject);
          }
          _tmpActualPfObject = JsonDBConverter.toJsonObject(_tmp_2);
          final JsonObject _tmpConnKVAObject;
          final String _tmp_3;
          if (_stmt.isNull(_columnIndexOfConnKVAObject)) {
            _tmp_3 = null;
          } else {
            _tmp_3 = _stmt.getText(_columnIndexOfConnKVAObject);
          }
          _tmpConnKVAObject = JsonDBConverter.toJsonObject(_tmp_3);
          final JsonObject _tmpCustNoObject;
          final String _tmp_4;
          if (_stmt.isNull(_columnIndexOfCustNoObject)) {
            _tmp_4 = null;
          } else {
            _tmp_4 = _stmt.getText(_columnIndexOfCustNoObject);
          }
          _tmpCustNoObject = JsonDBConverter.toJsonObject(_tmp_4);
          _item = new CustomerData(_tmpPhaseType,_tmpPhase,_tmpCustomerNumber,_tmpCustomerType,_tmpStatus,_tmpPhaseObject,_tmpActualKWObject,_tmpActualPfObject,_tmpConnKVAObject,_tmpCustNoObject);
          _item.id = (int) (_stmt.getLong(_columnIndexOfId));
          _result.add(_item);
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public List<CustomerData> getUniqueCustomers() {
    final String _sql = "SELECT * FROM ConsumerDetails\n"
            + "GROUP BY customerNumber\n";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfPhaseType = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "phaseType");
        final int _columnIndexOfPhase = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "phase");
        final int _columnIndexOfCustomerNumber = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "customerNumber");
        final int _columnIndexOfCustomerType = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "customerType");
        final int _columnIndexOfStatus = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "status");
        final int _columnIndexOfPhaseObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "phaseObject");
        final int _columnIndexOfActualKWObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "actualKWObject");
        final int _columnIndexOfActualPfObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "actualPfObject");
        final int _columnIndexOfConnKVAObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "connKVAObject");
        final int _columnIndexOfCustNoObject = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "custNoObject");
        final List<CustomerData> _result = new ArrayList<CustomerData>();
        while (_stmt.step()) {
          final CustomerData _item;
          final String _tmpPhaseType;
          if (_stmt.isNull(_columnIndexOfPhaseType)) {
            _tmpPhaseType = null;
          } else {
            _tmpPhaseType = _stmt.getText(_columnIndexOfPhaseType);
          }
          final int _tmpPhase;
          _tmpPhase = (int) (_stmt.getLong(_columnIndexOfPhase));
          final String _tmpCustomerNumber;
          if (_stmt.isNull(_columnIndexOfCustomerNumber)) {
            _tmpCustomerNumber = null;
          } else {
            _tmpCustomerNumber = _stmt.getText(_columnIndexOfCustomerNumber);
          }
          final String _tmpCustomerType;
          if (_stmt.isNull(_columnIndexOfCustomerType)) {
            _tmpCustomerType = null;
          } else {
            _tmpCustomerType = _stmt.getText(_columnIndexOfCustomerType);
          }
          final int _tmpStatus;
          _tmpStatus = (int) (_stmt.getLong(_columnIndexOfStatus));
          final JsonObject _tmpPhaseObject;
          final String _tmp;
          if (_stmt.isNull(_columnIndexOfPhaseObject)) {
            _tmp = null;
          } else {
            _tmp = _stmt.getText(_columnIndexOfPhaseObject);
          }
          _tmpPhaseObject = JsonDBConverter.toJsonObject(_tmp);
          final JsonObject _tmpActualKWObject;
          final String _tmp_1;
          if (_stmt.isNull(_columnIndexOfActualKWObject)) {
            _tmp_1 = null;
          } else {
            _tmp_1 = _stmt.getText(_columnIndexOfActualKWObject);
          }
          _tmpActualKWObject = JsonDBConverter.toJsonObject(_tmp_1);
          final JsonObject _tmpActualPfObject;
          final String _tmp_2;
          if (_stmt.isNull(_columnIndexOfActualPfObject)) {
            _tmp_2 = null;
          } else {
            _tmp_2 = _stmt.getText(_columnIndexOfActualPfObject);
          }
          _tmpActualPfObject = JsonDBConverter.toJsonObject(_tmp_2);
          final JsonObject _tmpConnKVAObject;
          final String _tmp_3;
          if (_stmt.isNull(_columnIndexOfConnKVAObject)) {
            _tmp_3 = null;
          } else {
            _tmp_3 = _stmt.getText(_columnIndexOfConnKVAObject);
          }
          _tmpConnKVAObject = JsonDBConverter.toJsonObject(_tmp_3);
          final JsonObject _tmpCustNoObject;
          final String _tmp_4;
          if (_stmt.isNull(_columnIndexOfCustNoObject)) {
            _tmp_4 = null;
          } else {
            _tmp_4 = _stmt.getText(_columnIndexOfCustNoObject);
          }
          _tmpCustNoObject = JsonDBConverter.toJsonObject(_tmp_4);
          _item = new CustomerData(_tmpPhaseType,_tmpPhase,_tmpCustomerNumber,_tmpCustomerType,_tmpStatus,_tmpPhaseObject,_tmpActualKWObject,_tmpActualPfObject,_tmpConnKVAObject,_tmpCustNoObject);
          _item.id = (int) (_stmt.getLong(_columnIndexOfId));
          _result.add(_item);
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public void deleteByCustomerNumber(final String customerNumber) {
    final String _sql = "DELETE FROM ConsumerDetails WHERE customerNumber = ?";
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        int _argIndex = 1;
        if (customerNumber == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindText(_argIndex, customerNumber);
        }
        _stmt.step();
        return null;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public void deleteAll() {
    final String _sql = "DELETE FROM ConsumerDetails";
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        _stmt.step();
        return null;
      } finally {
        _stmt.close();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
