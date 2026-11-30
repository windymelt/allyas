package dev.capslock.allyas

import com.monovore.decline.*

import scalanative.runtime.filename

inline def eprintln(msg: String): Unit = Console.err.println(msg)


case class Config(configFile: Option[String])


object Main:
  val command = Command(
    name = "ally",
    header = "A command aliasing tool",
  )(Opts.unit)

  def main(args: Array[String]): Unit =
    if args.length > 0 && args(0) == "shim" then
      val exitCode = runShim()
      sys.exit(exitCode)
    else if whoami == "ally" then
      command.parse(args.toList) match
        case Left(help) =>
          eprintln(help.toString)
          sys.exit(1)
        case Right(_) =>
          val config = Config(Environments.ALLY_CONF)
          val exitCode = run(config, Array.empty)
          sys.exit(exitCode)
    else
      val config = Config(Environments.ALLY_CONF)
      val exitCode = run(config, args)
      sys.exit(exitCode)

  private def whoami: String =
    if filename.startsWith("/") then os.Path(filename).baseName
    else os.RelPath(filename).baseName

  /** Reads and parses the config file. On failure, prints the reason and
   *  returns the exit code as Left.
   */
  private def loadConfig(confFile: String): Either[Int, Map[String, String]] =
    val confString =
      try Right(os.read(os.Path(confFile, os.pwd)))
      catch
        case e: Exception =>
          eprintln(s"*** Ally: Error reading config file: ${e.getMessage}")
          Left(1)

    confString.flatMap: s =>
      val parser = SExpressionParser()
      val conf = parser.parse(parser.config, s)
      if conf.successful then Right(conf.get)
      else
        eprintln(s"*** Ally: Error parsing config file: ${conf.toString}")
        Left(1)

  def run(config: Config, args: Array[String] = Array.empty): Int =
    config.configFile match
      case None =>
        eprintln("*** Ally: Please set the ALLY_CONF environment variable.")
        1
      case Some(confFile) =>
        if Environments.ALLY_VERBOSE then eprintln(s"*** Ally: Using config file: $confFile")
        loadConfig(confFile).fold(identity, execute(_, args))

  private def execute(conf: Map[String, String], args: Array[String]): Int =
    conf.get(whoami) match
      case Some(cmd) =>
        val quotedArgs = args.map(arg => s"'${arg.replace("'", "'\\''")}'")
        val fullCommand = if quotedArgs.nonEmpty then s"$cmd ${quotedArgs.mkString(" ")}"
        else cmd

        if Environments.ALLY_VERBOSE then eprintln(s"*** Ally: Executing command: $fullCommand")
        val shell = sys.env.get("SHELL").getOrElse("sh")
        val proc = os
          .proc(shell, "-c", fullCommand)
          .call(
            cwd = os.pwd,
            stdin = os.Inherit,
            stdout = os.Inherit,
            stderr = os.Inherit,
          )
        proc.exitCode
      case None =>
        eprintln(s"*** Ally: Unknown command: $whoami")
        eprintln("Available commands:")
        conf.keys.foreach(eprintln)
        127

  def runShim(): Int = (Environments.ALLY_CONF, Environments.ALLY_SHIM_DIR) match
    case (None, _) =>
      eprintln("*** Ally: Please set the ALLY_CONF environment variable.")
      1
    case (_, None) =>
      eprintln("*** Ally: Please set the ALLY_SHIM_DIR environment variable.")
      1
    case (Some(confFile), Some(shimDir)) =>
      loadConfig(confFile).fold(identity, createShims(_, shimDir))

  private def createShims(conf: Map[String, String], shimDir: String): Int =
    val executablePath = if filename.startsWith("/") then os.Path(filename)
    else os.pwd / os.RelPath(filename)
    val shimDirPath = os.Path(shimDir)

    try
      if !os.exists(shimDirPath) then
        os.makeDir.all(shimDirPath)
        println(s"Created shim directory: $shimDir")

      val createdLinks = conf.keys.map: aliasName =>
          val linkPath = shimDirPath / aliasName
          if os.exists(linkPath) then os.remove(linkPath)
          os.symlink(linkPath, executablePath)
          aliasName
        .toList

      println(s"Created ${createdLinks.size} symlinks in $shimDir:")
      createdLinks.foreach(name => println(s"  $name"))
      0
    catch
      case e: Exception =>
        eprintln(s"*** Ally: Error creating symlinks: ${e.getMessage}")
        1
  end createShims
end Main
