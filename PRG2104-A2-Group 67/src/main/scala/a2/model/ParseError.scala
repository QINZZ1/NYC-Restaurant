package a2.model

sealed trait ParseError

case class WrongColumnCount(
                           expected: Int,
                           actual: Int
                           ) extends ParseError

case class MissingField(
                       column: String
                       ) extends ParseError

case class InvalidNumber(
                     column: String,
                     value: String
                     ) extends ParseError

case class DuplicateRecord(
                         record: String
                         ) extends ParseError