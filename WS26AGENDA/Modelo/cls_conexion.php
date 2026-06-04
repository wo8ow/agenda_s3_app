<?php
require_once('../Config/config.php');
class cls_conexion{
    public $conexion;

    public function conectar(){
        $this->conexion = mysqli_connect(host,usuario,clave,db);
        if(!$this->conexion){
            die("Error al conectar a la base de datos");
            mysqli_set_charset($this->conexion,"utf8");
            return $this->conexion;
        
        }
    }
}
?>