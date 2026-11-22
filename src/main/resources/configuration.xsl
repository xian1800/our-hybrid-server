<?xml version="1.0" encoding="UTF-8"?>

<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:c="http://www.esei.uvigo.es/dai/hybridserver">

    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <xsl:template match="/c:configuration">
        <html>
            <head>
                <meta charset="UTF-8"/>
                <title>Hybrid Server configuration</title>
            </head>
            <body>
                <h1>Hybrid Server configuration</h1>

                <h2>Connections</h2>
                <dl>
                    <dt>HTTP port</dt>
                    <dd><xsl:value-of select="c:connections/c:http"/></dd>
                    <dt>Web service URL</dt>
                    <dd><xsl:value-of select="c:connections/c:webservice"/></dd>
                    <dt>Number of clients</dt>
                    <dd><xsl:value-of select="c:connections/c:numClients"/></dd>
                </dl>

                <h2>Database</h2>
                <dl>
                    <dt>User</dt>
                    <dd><xsl:value-of select="c:database/c:user"/></dd>
                    <dt>Password</dt>
                    <dd><xsl:value-of select="c:database/c:password"/></dd>
                    <dt>URL</dt>
                    <dd><xsl:value-of select="c:database/c:url"/></dd>
                </dl>

                <h2>Servers</h2>
                <table border="1">
                    <thead>
                        <tr>
                            <th>Name</th>
                            <th>WSDL</th>
                            <th>Namespace</th>
                            <th>Service</th>
                            <th>HTTP address</th>
                        </tr>
                    </thead>
                    <tbody>
                        <xsl:for-each select="c:servers/c:server">
                            <tr>
                                <td><xsl:value-of select="@name"/></td>
                                <td><xsl:value-of select="@wsdl"/></td>
                                <td><xsl:value-of select="@namespace"/></td>
                                <td><xsl:value-of select="@service"/></td>
                                <td><xsl:value-of select="@httpAddress"/></td>
                            </tr>
                        </xsl:for-each>
                    </tbody>
                </table>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
