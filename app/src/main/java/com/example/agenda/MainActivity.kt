package com.example.agenda

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONException
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    //Se declaran las variables de esta forma porque kotlin no permite variables sin inicializar
    lateinit var txtusu: EditText
    lateinit var txtcla: EditText
    lateinit var btningresar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //Solo sirve para pruebas con el emulador, con telefono real tocaria poner la ip del servidor pc
        var url="http://10.0.2.2/WS26AGENDA/Api/persona.php"

        //Llamo a la funcion mapeo donde inicio las variables, creando una objeto de tipo json que va a obtener
        //los datos ingresados a traves de la entrada de teclado


        mapeo()
        btningresar.setOnClickListener {
            val datos= JSONObject()
            datos.put("accion","loggin")
            datos.put("usuario",txtusu.text.toString())
            datos.put("clave",txtcla.text.toString())
            val rq= Volley.newRequestQueue(this)
            val jsor= JsonObjectRequest(Request.Method.POST,url,datos,
                {s->
                    try{
                        val obj =(s)
                        if(obj.getBoolean("estado")){
                            val codigo=obj.getString("codigo")
                            Toast.makeText(this, "Ingreso correcto", Toast.LENGTH_LONG).show()
                            val f = Intent(this, ActivityContactos::class.java)
                            f.putExtra("cod_persona",codigo)
                            startActivity(f)
                        }
                        else{
                            Toast.makeText(this, obj.getString("mensaje"), Toast.LENGTH_LONG).show()
                        }
                    }
                    catch (e: JSONException)
                    {
                        Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show()
                    }
                },{
                    volleyError ->
                    Toast.makeText(this,volleyError.message, Toast.LENGTH_LONG).show()
                }
            )
            rq.add(jsor)
        }
    }

    fun mapeo(){
        txtusu=findViewById<EditText>(R.id.txt_usu)
        txtcla=findViewById<EditText>(R.id.txt_cla)
        btningresar=findViewById<Button>(R.id.btn_ingresar)
    }
}