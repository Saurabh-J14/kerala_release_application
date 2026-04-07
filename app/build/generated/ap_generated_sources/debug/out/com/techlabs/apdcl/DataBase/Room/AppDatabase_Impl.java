package com.techlabs.apdcl.DataBase.Room;

import androidx.annotation.NonNull;
import androidx.room.InvalidationTracker;
import androidx.room.RoomOpenDelegate;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.SQLite;
import androidx.sqlite.SQLiteConnection;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation", "removal"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile CustomerDataDao _customerDataDao;

  @Override
  @NonNull
  protected RoomOpenDelegate createOpenDelegate() {
    final RoomOpenDelegate _openDelegate = new RoomOpenDelegate(4, "c3b93260d5901c46f403c3558aa6e055", "f06f28591dac27fd70085c8a0061a757") {
      @Override
      public void createAllTables(@NonNull final SQLiteConnection connection) {
        SQLite.execSQL(connection, "CREATE TABLE IF NOT EXISTS `ConsumerDetails` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `phaseType` TEXT, `phase` INTEGER NOT NULL, `customerNumber` TEXT, `customerType` TEXT, `status` INTEGER NOT NULL, `phaseObject` TEXT, `actualKWObject` TEXT, `actualPfObject` TEXT, `connKVAObject` TEXT, `custNoObject` TEXT)");
        SQLite.execSQL(connection, "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        SQLite.execSQL(connection, "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'c3b93260d5901c46f403c3558aa6e055')");
      }

      @Override
      public void dropAllTables(@NonNull final SQLiteConnection connection) {
        SQLite.execSQL(connection, "DROP TABLE IF EXISTS `ConsumerDetails`");
      }

      @Override
      public void onCreate(@NonNull final SQLiteConnection connection) {
      }

      @Override
      public void onOpen(@NonNull final SQLiteConnection connection) {
        internalInitInvalidationTracker(connection);
      }

      @Override
      public void onPreMigrate(@NonNull final SQLiteConnection connection) {
        DBUtil.dropFtsSyncTriggers(connection);
      }

      @Override
      public void onPostMigrate(@NonNull final SQLiteConnection connection) {
      }

      @Override
      @NonNull
      public RoomOpenDelegate.ValidationResult onValidateSchema(
          @NonNull final SQLiteConnection connection) {
        final Map<String, TableInfo.Column> _columnsConsumerDetails = new HashMap<String, TableInfo.Column>(11);
        _columnsConsumerDetails.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsumerDetails.put("phaseType", new TableInfo.Column("phaseType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsumerDetails.put("phase", new TableInfo.Column("phase", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsumerDetails.put("customerNumber", new TableInfo.Column("customerNumber", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsumerDetails.put("customerType", new TableInfo.Column("customerType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsumerDetails.put("status", new TableInfo.Column("status", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsumerDetails.put("phaseObject", new TableInfo.Column("phaseObject", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsumerDetails.put("actualKWObject", new TableInfo.Column("actualKWObject", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsumerDetails.put("actualPfObject", new TableInfo.Column("actualPfObject", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsumerDetails.put("connKVAObject", new TableInfo.Column("connKVAObject", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsumerDetails.put("custNoObject", new TableInfo.Column("custNoObject", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final Set<TableInfo.ForeignKey> _foreignKeysConsumerDetails = new HashSet<TableInfo.ForeignKey>(0);
        final Set<TableInfo.Index> _indicesConsumerDetails = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoConsumerDetails = new TableInfo("ConsumerDetails", _columnsConsumerDetails, _foreignKeysConsumerDetails, _indicesConsumerDetails);
        final TableInfo _existingConsumerDetails = TableInfo.read(connection, "ConsumerDetails");
        if (!_infoConsumerDetails.equals(_existingConsumerDetails)) {
          return new RoomOpenDelegate.ValidationResult(false, "ConsumerDetails(com.techlabs.apdcl.DataBase.Room.CustomerData).\n"
                  + " Expected:\n" + _infoConsumerDetails + "\n"
                  + " Found:\n" + _existingConsumerDetails);
        }
        return new RoomOpenDelegate.ValidationResult(true, null);
      }
    };
    return _openDelegate;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final Map<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final Map<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "ConsumerDetails");
  }

  @Override
  public void clearAllTables() {
    super.performClear(false, "ConsumerDetails");
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final Map<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(CustomerDataDao.class, CustomerDataDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final Set<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public CustomerDataDao customerDataDao() {
    if (_customerDataDao != null) {
      return _customerDataDao;
    } else {
      synchronized(this) {
        if(_customerDataDao == null) {
          _customerDataDao = new CustomerDataDao_Impl(this);
        }
        return _customerDataDao;
      }
    }
  }
}
