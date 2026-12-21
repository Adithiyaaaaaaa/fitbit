package com.freefit.pulse

import java.io.*
import java.net.URLDecoder
import java.net.URLEncoder
import java.time.LocalDate
import java.util.UUID
import java.util.zip.CRC32

data class Record(val id:String,val log:Log)

object Archive {
    const val HEADER="FreeFit-Pulse\t1\tid\tdate\tmode\tname-url-utf8\tamount\tcount"
    private fun CRC32.line(s:String)=update((s+"\n").toByteArray())
    private fun checkRecord(record:Record){
        val (id,l)=record
        require(UUID.fromString(id).toString()==id)
        require(l.day.length==10 && LocalDate.parse(l.day).year in 1900..9999)
        require(l.name.isNotBlank() && l.name.length<=60 && '\u0000' !in l.name)
        require(l.a in 0.0..99999.0 && l.b in 0..99999)
        require(when(l.mode){
            0,1,2,3 -> l.b>0
            4 -> true
            5 -> l.a%1.0==0.0
            6 -> l.a>0
            else -> false
        })
    }
    fun write(out:Writer,source:((Record)->Unit)->Unit):Int{
        val crc=CRC32()
        var n=0
        out.write(HEADER+"\n")
        source{r->
            checkRecord(r)
            val l=r.log
            val s=listOf(r.id,l.day,l.mode,URLEncoder.encode(l.name,"UTF-8"),l.a,l.b).joinToString("\t")
            crc.line(s)
            out.write(s+"\n")
            n++
        }
        out.write("END\t$n\t${crc.value}\n")
        out.flush()
        return n
    }
    // Caller wraps the entire stream in one transaction, including footer verification.
    fun read(input:Reader,accept:(Record)->Unit):Int{
        val reader=input.buffered()
        fun next():String?{
            val s=StringBuilder()
            while(true){
                val c=reader.read()
                if(c<0){require(s.isEmpty());return null}
                if(c==10)return s.toString().removeSuffix("\r")
                require(s.length<1024 && c in 1..127)
                s.append(c.toChar())
            }
        }
        require(next()==HEADER)
        val crc=CRC32()
        var n=0
        while(true){
            val s=requireNotNull(next())
            if(s.startsWith("END\t")){
                require(s=="END\t$n\t${crc.value}" && next()==null)
                return n
            }
            val p=s.split('\t')
            require(p.size==6)
            val name=URLDecoder.decode(p[3],"UTF-8")
            require(URLEncoder.encode(name,"UTF-8")==p[3])
            val r=Record(p[0],Log(p[1],p[2].toInt(),name,p[4].toDouble(),p[5].toInt()))
            checkRecord(r)
            crc.line(s)
            accept(r)
            n++
        }
    }
}
