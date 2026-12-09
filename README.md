# Exporting data from Lotus Notes to Microsoft Excel

### README.md (English)

## Description

This project is an instrument for exporting data from a Lotus Notes database to a Microsoft Excel file. It uses an XML configuration file to set export parameters.

### Project Compilation

When building the project using the attached Maven configuration (`pom.xml`), all dependencies (jar files) required to subsequently run the application will be copied to the `lib` folder (see `<outputDirectory>` in the `pom.xml` snippet below).

```xml
<!-- Copy project dependency -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-dependency-plugin</artifactId>
    <version>3.4.0</version>
    <executions>
        <execution>
            <id>copy-dependencies</id>
            <phase>package</phase>
            <goals>
                <goal>copy-dependencies</goal>
            </goals>
            <configuration>
                <!-- exclude junit, we need runtime dependency only -->
                <includeScope>runtime</includeScope>
                <outputDirectory>\${project.build.directory}/lib/</outputDirectory>
            </configuration>
        </execution>
    </executions>
</plugin>
```

Maven launch example:

```sh
mvn clean package
```

## Configuration

### Configuration File `config.xml`

The `config.xml` configuration file contains parameters for exporting data from a Lotus Notes database to an Excel file. Below are the parameters that can be configured:

- **server**: Name of the Lotus Notes server.
- **filename**: Name of the Lotus Notes database file. For Unix/Linux servers, it is case-sensitive. Always use a forward slash as a separator. Works in all operating systems!
- **search**: Expression to search for documents in the database. The expression syntax is described in the IBM Domino Designer Help.
- **view**: Name of the view for searching documents in the database. If empty, the search formula above will be used.
- **keys**: Keys for searching documents in the view. If empty, all documents from the view will be used. Consists of an array of **key** elements with the `position` attribute indicating the position of the key in a multivalue key. Each **key** contains a set of fields:
    - `type` - Lotus Notes data type, allowed values: Integer, Double, String, DateTime, DateRange.
    - `value` - key value.
- **output**: Name of the Microsoft Excel file to save the export results. You can include the current date and time in the file name as follows: `output-{date:ddMMyyyyHHmmss}.xlsx` — this will be converted to `output-03122026125500.xlsx`. [java.time.format.DateTimeFormatter](https://oracle.com) is used for date formatting. Do not use characters invalid for file names in your file system as date and time separators, such as colons in macOS or forward slashes in Linux.
- **fields**: List of fields to export. Consists of **field** elements, each containing a set of fields:
    - `position` - column number in the Microsoft Excel file.
    - `value` - document field name in Lotus Notes or `@formula` to calculate the value.
    - `title` - column name in the Microsoft Excel file.

Example of `config.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <server>Lotus Notes server name</server>
    <filename>Lotus Notes database file name</filename>
    <search>An expression for searching data in a database</search>
    <view>View name for searching documents in the database</view>
    <keys>
        <key position="Key position">
            <type>Data type of key (Integer, Double, String, DateTime, DateRange)</type>
            <value>Key value</value>
        </key>
    </keys>
    <output>Microsoft Excel file name to save export results</output>
    <fields>
        <field position="Field position">
            <title>Column name in the Microsoft Excel file</title>
            <value>Document field name in Lotus Notes or @formula for calculating the value</value>
        </field>
    </fields>
</configuration>
```

### Export Launch Example

To launch the export, use the `run.cmd` file located in the project root.

```cmd
@echo off
chcp 1251
set JAVA_HOME=%CD%\jre
set NOTES_HOME=C:\Program Files (x86)\IBM\Notes
set OJAVA_HOME=%JAVA_HOME%
set OPATH=%PATH%;%JAVA_HOME%\bin
set PATH=%NOTES_HOME%;%PATH%
set JAVA_HOME=%NOTES_HOME%\jvm
"%JAVA_HOME%\bin\java.exe" -version
"%JAVA_HOME%\bin\java.exe" -jar export2excel-0.0.1-SNAPSHOT.jar -config %1 %2
set JAVA_HOME=%OJAVA_HOME%
set PATH=%OPATH%
```

Example usage:

```sh
run.cmd CONFIGURATION_FILE_NAME.xml OTHER_PARAMETERS
```

#### Additional Launch Parameters for the Export Class

- `c` or `config` - configuration file name.
- `s` or `silent` - silent mode, without outputting messages during the data export process.
- `h` or `help` - display help for launch parameters.


### README.md (Russian)

## Описание

Этот проект представляет собой инструмент для выгрузки данных из базы данных Lotus Notes в файл Microsoft Excel. Он
использует конфигурационный файл XML для настройки параметров выгрузки.

### Сборка проекта

При сборке проекта с помощью приложенной конфигурации Maven (pom.xml) все необходимые для последующего запуска
приложения зависимости (jar-файлы) будут скопированы в папку `lib` (см. `<outputDirectory>` в фрагменте файла pom.xml ниже).
```xml
<!-- Copy project dependency -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-dependency-plugin</artifactId>
    <version>3.4.0</version>
    <executions>
        <execution>
            <id>copy-dependencies</id>
            <phase>package</phase>
            <goals>
                <goal>copy-dependencies</goal>
            </goals>
            <configuration>
                <!-- exclude junit, we need runtime dependency only -->
                <includeScope>runtime</includeScope>
                <outputDirectory>${project.build.directory}/lib/</outputDirectory>
            </configuration>
        </execution>
    </executions>
</plugin>
```

Пример запуска Maven:
```sh
mvn clean package
```

## Конфигурация

### Файл конфигурации `config.xml`

Конфигурационный файл `config.xml` содержит параметры для выгрузки данных из базы Lotus Notes в файл Excel. Ниже
приведены параметры, которые можно настроить:

- **server**: Имя сервера Lotus Notes.
- **filename**: Имя файла базы данных Lotus Notes. Для Unix/Linux серверов регистрозависимо. В качестве разделителя
  всегда используйте прямой слэш. Работает во всех ОС!
- **search**: Выражение для поиска документов в базе данных. Синтаксис выражения см в IBM Domino Designer Help.
- **view**: Имя представления (view) для поиска документов в базе данных. Если пусто, будет использоваться поиск по
  формуле выше.
- **keys**: Ключи для поиска документов в представлении. Если пусто, то все документы из представления. Состоит из
  массива элементов **key** с атрибутом `position`, указывающим на позицию key в multivalue ключе. Каждый **key**
  содержит набор полей:
    - `type` - тип данных Lotus Notes, допускается: Integer, Double, String, DateTime, DateRange.
    - `value` - значение ключа.
- **output**: Имя файла Microsoft Excel для сохранения результатов выгрузки. Можно указать в имени файла текущую дату и
  время следующим образом `output-{date:ddMMyyyyHHmmss}.xlsx` - это будет преобразовано в `output-03122026125500.xlsx`.
  Для форматирования даты
  используется [java.time.format.DateTimeFormatter](https://docs.oracle.com/javase/8/docs/api/java/time/format/DateTimeFormatter.html).
  Не используете в качестве разделителей даты и времени символы недопустимые в имени файла для вашей файловой системы,
  например двоеточия в Mac OS или прямой слэш в Linux.
- **fields**: Список полей для выгрузки. Состоит из элементов **field**, каждый из которых содержит набор полей:
    - `position` - номер столбца в файле Microsoft Excel.
    - `value` - имя поля документа Lotus Notes или @формула для вычисления значения.
    - `title` - наименование столбца в файле Microsoft Excel.

Пример файла `config.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <server>Имя сервера Lotus Notes</server>
    <filename>Имя файла базы данных Lotus Notes</filename>
    <search>Выражение для поиска документов в базе данных</search>
    <view>Имя представления (view) для поиска документов в базе данных</view>
    <keys>
        <key position="Позиция ключа">
            <type>Тип данных ключа (Integer, Double, String, DateTime, DateRange)</type>
            <value>Значение ключа</value>
        </key>
    </keys>
    <output>Имя файла Microsoft Excel для сохранения результатов выгрузки</output>
    <fields>
        <field position="Позиция поля">
            <title>Название столбца в файле Microsoft Excel</title>
            <value>Имя поля документа Lotus Notes или @формула для вычисления значения</value>
        </field>
    </fields>
</configuration>
```

### Пример запуска выгрузки

Для запуска выгрузки используйте файл `run.cmd`, который расположен в корне проекта.

```cmd
@echo off
chcp 1251
set JAVA_HOME=%CD%\jre
set NOTES_HOME=C:\Program Files (x86)\IBM\Notes
set OJAVA_HOME=%JAVA_HOME%
set OPATH=%PATH%;%JAVA_HOME%\bin
set PATH=%NOTES_HOME%;%PATH%
set JAVA_HOME=%NOTES_HOME%\jvm
"%JAVA_HOME%\bin\java.exe" -version
"%JAVA_HOME%\bin\java.exe" -jar export2excel-0.0.1-SNAPSHOT.jar -config %1 %2
set JAVA_HOME=%OJAVA_HOME%
set PATH=%OPATH%
```

Пример использования:

```sh
run.cmd ИМЯ_ФАЙЛА_КОНФИГУРАЦИИ.xml ДОПОЛНИТЕЛЬНЫЕ_ПАРАМЕТРЫ
```

#### Дополнительные параметры запуска класса Export

- `c` или `config` - имя файла конфигурации.
- `s` или `silent` - тихий режим, без ввода сообщений в процессе выгрузки данных.
- `h` или `help` - вывод подсказки по параметрам запуска.
