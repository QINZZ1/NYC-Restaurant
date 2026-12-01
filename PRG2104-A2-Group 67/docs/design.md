# Project Design

Date: 1/12/2026

## 1. Project Information

Group Number: 67
Dataset: 4 - NYC Restaurants: Food Ordering & Delivery
Distinction Challenge: D2 - Dataset-generic analyses

## 2. Group Parameters

- N = 5
- AGG = Median
- P = 35%
- Q4 Twist = Buckets

## 3. Package Structure

1. a2.model --> Row, ParseError, LoadResult
2. a2.io --> CsvLoader, CsvParser
3. a2.analysis --> Analysis, Helpers, Q1-Q4, DatasetRecord
4. a2.report --> DataQualityReport, AnalysisReport
5. a2 --> Main.scala

## 4. Data Model

- Represent all nine CSV columns.
- Store rating as String to retain "Not given".

1. Row.scala --> Case class, field types and immutable data
2. ParseError.scala --> Sealed trait, ADT and error representation
3. LoadResult.scala --> Accepted row, rejected errors and calculated counts

## 5. Analysis Trait

1. name: String --> Identifies the analytical question
2. run(rows: Seq[Row]): R --> To processes accepted records and returns an analytical result

## 6. ParseError ADT

1. WrongColumnCount --> A record has an incorrect number of columns
2. Missingfield --> A required field is empty or missing
3. InvalidNumber --> A required numeric field contains an inavlid number 
4. DuplicateRecord --> A record is identical to previously 

## 7. CSV Loading and Validation

### 7.1 CSV Loading Workflow
```mermaid
flowchart TD
    A[Read CSV file] --> B[Split CSV records]
    B --> C[Retrieve header]
    C --> D[Process records]
    D --> E{Valid record?}
    E -->|Yes| F[Accept record]
    E -->|No| G[Reject record]
    F --> H[Loading result]
    G --> H
```

### 7.2 Validation Rules

| Validation Rule | Method | Description |
|---|---|---|
| Column Count | `validateColumnCount()` | [Explain column count checking] |
| Missing Fields | `validateMissingFields()` | [Explain required field checking] |
| Invalid Numbers | `validateNumericFields()` | [Explain numeric and finite value checking] |
| Duplicate Records | `validateDuplicate()` | [Explain duplicate detection] |

### 7.3 Error Handling

1. Try --> Handles file-reading failures
2. Using --> Automatically closes the file resource
3. Either --> Represents record validation success or failure 
4. Left(ParseError) --> Represents a rejected record 
5. Right(Row) --> Represents a successfully validated records
6. foldLeft --> Collects accepted rows and rejected errors without stopping the entire process
7. LoadResult --> Stores accepted rows and rejected errors


### 7.4 Data Quality Results

The following results were obtained by running the
program on Dataset 4 (NYC Restaurants).

| Metric | Result |
|---|---:|
| Total Records Read | 1898 |
| Accepted Records | 1898 |
| Rejected Records | 0 |
| Acceptance Rate | 100% |

#### Program Output

```text
== DATA QUALITY ==
read|1898
accepted|1898
rejected|0
```

#### Data Quality Consistency

Read = Accepted + Rejected

1898 = 1898 + 0

## 8. Distinction Challenge - D2

[Identify the second dataset and explain how the
group plans to support both datasets.]