package net.funbari.common.mail

import java.io.UnsupportedEncodingException
import javax.mail.Address
import javax.mail.internet.InternetAddress

open class JavaMail {
    var from: Address? = null
        protected set
    private val to: MutableList<Address> = ArrayList()
    private val cc: MutableList<Address> = ArrayList()
    private val bcc: MutableList<Address> = ArrayList()
    open var subject: String? = ""
    open var message: String? = ""
    open var isHtmlProtocol: Boolean = false

    val toLength: Int
        get() = this.to.size

    @Throws(UnsupportedEncodingException::class)
    open fun addTo(address: String, name: String) {
        to.add(InternetAddress(address, name, "iso-2022-jp"))
    }

    @Throws(UnsupportedEncodingException::class)
    open fun addCc(address: String, name: String) {
        cc.add(InternetAddress(address, name, "iso-2022-jp"))
    }

    open fun getToArray(): Array<Address> {
        return this.to.toTypedArray()
    }

    open fun getCcArray(): Array<Address> {
        return this.cc.toTypedArray()
    }

    open fun getBccArray(): Array<Address> {
        return this.bcc.toTypedArray()
    }

    @Throws(UnsupportedEncodingException::class)
    open fun addBcc(address: String, name: String) {
        bcc.add(InternetAddress(address, name, "iso-2022-jp"))
    }

    @Throws(UnsupportedEncodingException::class)
    open fun setFrom(address: String, name: String) {
        this.from = InternetAddress(address, name, "iso-2022-jp")
    }
}
