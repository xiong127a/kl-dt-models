package com.zb.kl.busi.twinArrange.resources.utill;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class SerializationOptions {

  public static final String PASSWORD_KEY = "password";
  private final Set<SerializationOption> options;
  private final String reason;
  private final String toString;

  private static String getInvalidOptionsString(SerializationOption option1, SerializationOption option2) {
    return "The [" + option1 + "] and [" + option2 + "] options cannot be simultaneously specified.";
  }

  public SerializationOptions(SerializationOption...options) {
    this("", options);
  }

  public SerializationOptions(Collection<SerializationOption> options) {
    this("", options.toArray(new SerializationOption[0]));
  }

  public SerializationOptions(String reason, Collection<SerializationOption> options) {
    this(reason, options.toArray(new SerializationOption[0]));
  }

  public SerializationOptions(String reason, SerializationOption...options) {
    String fixedReason = reason != null ? reason : "";
//    ArgumentValidator.validateNotNull(options, "Argument [options] cannot be null.");
    HashSet<SerializationOption> optionsSet = new HashSet<SerializationOption>(Arrays.asList(options));
    if (optionsSet.contains(ModeOption.IMPORT) && optionsSet.contains(ModeOption.EXPORT)) {
      throw new IllegalArgumentException(SerializationOptions.getInvalidOptionsString(ModeOption.IMPORT, ModeOption.EXPORT));
    }
    if (optionsSet.contains(ModeOption.IMPORT) && optionsSet.contains(ModeOption.DEFINITION_ONLY)) {
      throw new IllegalArgumentException(SerializationOptions.getInvalidOptionsString(ModeOption.IMPORT, ModeOption.DEFINITION_ONLY));
    }
    if (optionsSet.contains(UniversalOption.PASSWORD) && !optionsSet.contains(ModeOption.IMPORT) && !optionsSet.contains(ModeOption.EXPORT)) {
      throw new IllegalArgumentException("Universal options are not permitted without using [" + ModeOption.IMPORT + "] or [" + ModeOption.EXPORT + "] options.");
    }
    if (optionsSet.contains(SecurityOption.FILTER_PASSWORD_HASH_INFO) && optionsSet.contains(ModeOption.EXPORT)) {
      throw new IllegalArgumentException(SerializationOptions.getInvalidOptionsString(SecurityOption.FILTER_PASSWORD_HASH_INFO, ModeOption.EXPORT));
    }
    if (optionsSet.contains(SecurityOption.STRIP_SECRETS) && optionsSet.contains(ModeOption.IMPORT)) {
      throw new IllegalArgumentException(SerializationOptions.getInvalidOptionsString(SecurityOption.STRIP_SECRETS, ModeOption.IMPORT));
    }
    this.reason = fixedReason;
    this.options = Collections.unmodifiableSet(optionsSet);
    this.toString = optionsSet.toString();
  }

  public boolean isDefinitionOnly() {
    return this.options.contains(ModeOption.DEFINITION_ONLY);
  }

  public boolean isExport() {
    return this.options.contains(ModeOption.EXPORT);
  }

  public boolean isImport() {
    return this.options.contains(ModeOption.IMPORT);
  }

  public boolean isProgrammatic() {
    return this.options.contains(ModeOption.PROGRAMMATIC);
  }

  public boolean isPersistent() {
    return this.options.contains(ModeOption.PERSISTENCE);
  }

  public boolean needsPasswordMigration() {
    return this.options.contains(ImportOption.MIGRATE_PASSWORDS);
  }

  public boolean requiresActivatingEntities() {
    return this.options.contains(ImportOption.ACTIVATE_NEW_ENTITIES);
  }

  public boolean isImportingData() {
    return this.options.contains(ImportOption.IMPORT_DATA);
  }

  public boolean mustUseDefaultDataProvider() {
    return this.options.contains(ImportOption.USE_DEFAULT_DATA_PROVIDER);
  }

  public boolean isImportingSubsystems() {
    return this.options.contains(ImportOption.INCLUDE_SUBSYSTEMS);
  }

  public boolean isImportingEntityCollectionPermissions() {
    return this.options.contains(ImportOption.IMPORT_ENTITY_COLLECTION_PERMISSIONS);
  }

  public boolean mustOverwriteEntityCollectionPermissions() {
    return this.options.contains(ImportOption.OVERWRITE_ENTITY_COLLECTION_PERMISSIONS);
  }

  public boolean isExtensionImport() {
    return this.options.contains(ImportOption.EXTENSION);
  }

  public boolean forceUpdate() {
    return this.options.contains(ImportOption.FORCE_UPDATE);
  }

  public boolean isIgnoringDefaultValues() {
    return this.options.contains(ImportOption.IGNORE_DEFAULT_VALUES);
  }

  public boolean isUniversalPassword() {
    return this.options.contains(UniversalOption.PASSWORD);
  }

  public boolean isFilterPasswordHashInfo() {
    return this.options.contains(SecurityOption.FILTER_PASSWORD_HASH_INFO);
  }

  public boolean mustStripSecrets() {
    return this.options.contains(SecurityOption.STRIP_SECRETS);
  }

  public String getReason() {
    return this.reason;
  }

  public Collection<SerializationOption> getOptions() {
    return this.options;
  }

  public Collection<UniversalOption> getUniversalOptions() {
    HashSet<UniversalOption> universalOptions = new HashSet<UniversalOption>();
    for (SerializationOption option : this.options) {
      if (!(option instanceof UniversalOption)) {
        continue;
      }
      universalOptions.add((UniversalOption) option);
    }
    return Collections.unmodifiableSet(universalOptions);
  }

  @Override
  public String toString() {
    return this.toString;
  }

  public SerializationOptions cloneWithout(SerializationOption...options) {
    return this.cloneWithout(Arrays.asList(options));
  }

  public SerializationOptions cloneWithout(Collection<SerializationOption> options) {
    HashSet<SerializationOption> newOptions = new HashSet<SerializationOption>(this.options);
    newOptions.removeAll(options);
    return new SerializationOptions(this.reason, newOptions.toArray(new SerializationOption[0]));
  }

  public SerializationOptions cloneWith(SerializationOption...options) {
    return this.cloneWith(Arrays.asList(options));
  }

  public SerializationOptions cloneWith(Collection<SerializationOption> options) {
    HashSet<SerializationOption> newOptions = new HashSet<SerializationOption>(this.options);
    newOptions.addAll(options);
    return new SerializationOptions(this.reason, newOptions.toArray(new SerializationOption[0]));
  }

//  @Override
//  public boolean equals(Object obj) {
//    if (obj instanceof SerializationOptions) {
//      SerializationOptions comparedOptions = (SerializationOptions) obj;
//      return StringUtilities.areEquivalent(this.reason, comparedOptions.reason) && CollectionUtilities.isEqual(this.options, comparedOptions.options, true);
//    }
//    return false;
//  }

  @Override
  public int hashCode() {
    int hash = 5677;
    int counter = 0;
    hash ^= Integer.rotateLeft(this.reason.hashCode(), counter++);
    for (SerializationOption option : this.options) {
      hash ^= Integer.rotateLeft(option.hashCode(), counter++);
    }
    return hash;
  }

  public enum ImportOption implements SerializationOption
  {
    MIGRATE_PASSWORDS,
    ACTIVATE_NEW_ENTITIES,
    IMPORT_DATA,
    USE_DEFAULT_DATA_PROVIDER,
    INCLUDE_SUBSYSTEMS,
    IMPORT_ENTITY_COLLECTION_PERMISSIONS,
    OVERWRITE_ENTITY_COLLECTION_PERMISSIONS,
    EXTENSION,
    FORCE_UPDATE,
    IGNORE_DEFAULT_VALUES;

  }

  public enum UniversalOption implements SerializationOption
  {
    PASSWORD("password");

    private String serializedName;

    UniversalOption(String name) {
      this.serializedName = name;
    }

    public String getSerializedFlagName() {
      return this.serializedName;
    }

    public static UniversalOption fromSerializedName(String name) {
      switch (name) {
        case "password":
          return PASSWORD;
        default:
          return null;
      }
    }
  }

  public enum SecurityOption implements SerializationOption {
    FILTER_PASSWORD_HASH_INFO,
    STRIP_SECRETS;
  }

  public enum ModeOption implements SerializationOption {
    IMPORT,
    DEFINITION_ONLY,
    EXPORT,
    PROGRAMMATIC,
    PERSISTENCE;
  }

}

