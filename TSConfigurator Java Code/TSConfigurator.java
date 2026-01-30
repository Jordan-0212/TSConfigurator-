import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.List;
import java.util.regex.*;

public class TSConfigurator extends JFrame {

    private JTextArea terminal, logTextArea;
    private JComboBox<String> usbCombo, comCombo;
    private JPanel featurePanel;
    private JDialog loadingDialog;
    private static final String DFU_PATH = "C:\\dfu\\dfu-util-0.11-binaries\\win64\\dfu-util.exe";

    public TSConfigurator() {
        setTitle("TS-Configurator 2019 - USB Edition");
        setSize(1000,750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        /* ================= ACCESS ================= */
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JButton btnLogin = new JButton("Login");
        JPanel access = new JPanel(new GridLayout(3,2,8,8));
        access.setBorder(BorderFactory.createTitledBorder("Access Control"));
        access.add(new JLabel("Username")); access.add(txtUser);
        access.add(new JLabel("Password")); access.add(txtPass);
        access.add(new JLabel("")); access.add(btnLogin);

        /* ================= USB ================= */
        usbCombo = new JComboBox<>();
        JButton scanUSB = new JButton("Scan USB");
        JButton refreshUSB = new JButton("Refresh");
        JButton getInfo = new JButton("Get Info");
        JPanel usb = new JPanel(new GridLayout(5,2,8,8));
        usb.setBorder(BorderFactory.createTitledBorder("USB Device Control"));
        usb.add(new JLabel("USB Devices")); usb.add(usbCombo);
        usb.add(scanUSB); usb.add(refreshUSB);
        usb.add(getInfo);

        /* ================= COM ================= */
        comCombo = new JComboBox<>();
        JButton scanCOM = new JButton("Scan COM");
        JPanel com = new JPanel(new GridLayout(3,2,8,8));
        com.setBorder(BorderFactory.createTitledBorder("COM Port"));
        com.add(new JLabel("COM Port")); com.add(comCombo);
        com.add(scanCOM); com.add(new JLabel(""));

        /* ================= TOP ================= */
        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5,5,5,5); g.fill = GridBagConstraints.BOTH;
        g.gridx=0; g.weightx=0.35; top.add(access,g);
        g.gridx=1; g.weightx=0.4; top.add(usb,g);
        g.gridx=2; g.weightx=0.25; top.add(com,g);

        /* ================= TABS ================= */
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Device", devicePanel());
        tabs.add("Firmware Flasher", flasherPanel());

        featurePanel = new JPanel(new BorderLayout());
        featurePanel.add(top,BorderLayout.NORTH);
        featurePanel.add(tabs,BorderLayout.CENTER);

        /* ================= TERMINAL ================= */
        terminal = new JTextArea(); terminal.setEditable(false); terminal.setFont(new Font("Consolas",Font.PLAIN,12));
        JScrollPane scroll = new JScrollPane(terminal);
        JButton clear = new JButton("Clear");
        clear.addActionListener(e->terminal.setText(""));
        JPanel tTop = new JPanel(new FlowLayout(FlowLayout.RIGHT)); tTop.add(clear);
        JPanel termPanel = new JPanel(new BorderLayout());
        termPanel.setBorder(BorderFactory.createTitledBorder("Terminal")); 
        termPanel.add(tTop,BorderLayout.NORTH); termPanel.add(scroll,BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, featurePanel, termPanel);
        split.setResizeWeight(0.7);
        add(split);

        /* ================= EVENTS ================= */
        btnLogin.addActionListener(e->login(txtUser,txtPass));
        scanUSB.addActionListener(e->scanUSB());
        refreshUSB.addActionListener(e->scanUSB());
        scanCOM.addActionListener(e->scanCOM());
        getInfo.addActionListener(e->{
            String s=(String)usbCombo.getSelectedItem();
            if(s!=null) terminal.append("[INFO] "+s+"\n");
        });
        new Timer(8000,e->scanUSB()).start();
        scanUSB(); scanCOM();
        lock(featurePanel,false);
    }

    /* ================= LOCK ================= */
    private void lock(Container c,boolean en){
        for(Component comp:c.getComponents()){
            if(comp instanceof Container) lock((Container)comp,en);
            if(!(comp instanceof JTextField)
            && !(comp instanceof JPasswordField)
            && !(comp instanceof JButton && ((JButton)comp).getText().equals("Login"))){
                comp.setEnabled(en);
            }
        }
    }

    /* ================= LOADING ================= */
    private void showLoading(){
        loadingDialog=new JDialog(this,"Loading",true);
        loadingDialog.setSize(260,90); loadingDialog.setLocationRelativeTo(this); loadingDialog.setLayout(new BorderLayout());
        loadingDialog.add(new JLabel("Authenticating...",SwingConstants.CENTER), BorderLayout.NORTH);
        JProgressBar bar=new JProgressBar(); bar.setIndeterminate(true);
        loadingDialog.add(bar,BorderLayout.CENTER);
        SwingUtilities.invokeLater(()->loadingDialog.setVisible(true));
    }

    private void hideLoading(){ if(loadingDialog!=null) loadingDialog.dispose(); }

    /* ================= LOGIN ================= */
    private void login(JTextField user,JPasswordField pass){
        showLoading();
        SwingWorker<Boolean,Void> w=new SwingWorker<>(){
            protected Boolean doInBackground(){
                try{
                    String json="{\"username\":\""+user.getText()+"\",\"password\":\""+new String(pass.getPassword())+"\"}";
                    URL u=new URL("http://localhost:8080/api/auth/login");
                    HttpURLConnection c=(HttpURLConnection)u.openConnection();
                    c.setRequestMethod("POST"); c.setRequestProperty("Content-Type","application/json"); c.setDoOutput(true);
                    c.getOutputStream().write(json.getBytes());
                    return c.getResponseCode()==200;
                }catch(Exception e){ return false; }
            }
            protected void done(){
                hideLoading();
                try{
                    if(get()){
                        JOptionPane.showMessageDialog(TSConfigurator.this,"Login berhasil!","SUCCESS",JOptionPane.INFORMATION_MESSAGE);
                        lock(featurePanel,true);
                    }else{
                        JOptionPane.showMessageDialog(TSConfigurator.this,"Username / Password salah!","FAILED",JOptionPane.ERROR_MESSAGE);
                    }
                }catch(Exception ignored){}
            }
        };
        w.execute();
    }

    /* ================= DEVICE ================= */
    private JPanel devicePanel(){
        JPanel p=new JPanel(new GridLayout(5,3,8,8));
        p.add(new JLabel("Device Date")); p.add(new JTextField("17/08/2019")); p.add(new JButton("Write"));
        p.add(new JLabel("Device Time")); p.add(new JTextField("10:00:00")); p.add(new JButton("Write"));
        p.add(new JLabel("Device ID")); p.add(new JTextField("DEMOTSSERIES")); p.add(new JButton("Read"));
        p.add(new JLabel("Alarm Delay")); p.add(new JTextField("10")); p.add(new JButton("Read"));
        p.add(new JLabel("Send Type")); p.add(new JComboBox<>(new String[]{"RAW","HEX"})); p.add(new JButton("View All"));
        return p;
    }

    /* ================= USB ================= */
    private void scanUSB(){
        usbCombo.removeAllItems();
        terminal.append("\n=== USB SCAN ===\n");
        try{
            String cmd="powershell -Command \"Get-PnpDevice -PresentOnly | Where-Object { $_.InstanceId -like '*VID_*' } | ForEach-Object { Write-Output ($_.FriendlyName + '|' + $_.InstanceId) }\"";
            Process p=Runtime.getRuntime().exec(cmd);
            BufferedReader br=new BufferedReader(new InputStreamReader(p.getInputStream(),"UTF-8"));
            String line;
            while((line=br.readLine())!=null){
                String[] s=line.split("\\|");
                if(s.length<2) continue;
                Matcher m=Pattern.compile("VID_([0-9A-F]{4})&PID_([0-9A-F]{4})").matcher(s[1]);
                if(!m.find()) continue;
                String d=s[0]+" [VID:"+m.group(1)+" PID:"+m.group(2)+"]";
                usbCombo.addItem(d);
                terminal.append(d+"\n");
            }
        }catch(Exception e){ terminal.append("USB scan error\n"); }
    }

    /* ================= COM ================= */
    private void scanCOM(){
        comCombo.removeAllItems();
        try{
            Process p=Runtime.getRuntime().exec("powershell -Command \"[System.IO.Ports.SerialPort]::GetPortNames()\"");
            BufferedReader br=new BufferedReader(new InputStreamReader(p.getInputStream()));
            String l;
            while((l=br.readLine())!=null) comCombo.addItem(l.trim());
        }catch(Exception ignored){}
    }

    /* ================= FLASHER ================= */
    private JPanel flasherPanel(){
        JPanel p=new JPanel(new BorderLayout(8,8));
        logTextArea=new JTextArea(); logTextArea.setEditable(false);
        JButton choose=new JButton("Choose BIN/DFU");
        JButton flash=new JButton("Flash Firmware");
        JButton downloadFlash=new JButton("Download & Flash");

        JProgressBar bar=new JProgressBar(0,100); bar.setStringPainted(true);
        JLabel status=new JLabel("Status: Idle");

        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(choose); top.add(flash); top.add(downloadFlash); top.add(status);

        p.add(top,BorderLayout.NORTH);
        p.add(new JScrollPane(logTextArea),BorderLayout.CENTER);
        p.add(bar,BorderLayout.SOUTH);

        final File[] selectedFile=new File[1];

        choose.addActionListener(e->{
            JFileChooser fc=new JFileChooser();
            if(fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
                selectedFile[0]=fc.getSelectedFile();
                status.setText("Selected: "+selectedFile[0].getName());
            }
        });

        flash.addActionListener(e->{
            if(selectedFile[0]==null){
                JOptionPane.showMessageDialog(this,"Choose BIN/DFU file first!");
                return;
            }
            flashDFU(selectedFile[0],logTextArea,bar,status);
        });

        downloadFlash.addActionListener(e->{
            String url=JOptionPane.showInputDialog(this,"Enter URL of .bin or .dfu file:");
            if(url!=null && !url.isEmpty()){
                downloadAndFlash(url,logTextArea,bar,status);
            }
        });

        return p;
    }

    /* ================= FLASH DFU/BIN ================= */
    private void flashDFU(File file,JTextArea log,JProgressBar bar,JLabel status){
        SwingWorker<Boolean,Integer> w=new SwingWorker<>() {
            protected Boolean doInBackground(){
                try{
                    status.setText("Flashing...");
                    ProcessBuilder pb;
                    String path=file.getAbsolutePath();
                    if(path.endsWith(".dfu")){
                        pb=new ProcessBuilder(DFU_PATH,"-v","-a","0","-D",path,"-R");
                    } else if(path.endsWith(".bin")){
                        pb=new ProcessBuilder(DFU_PATH,"-v","-a","0","-s","0x08000000:leave","-D",path,"-R");
                    } else {
                        log.append("Unknown file type\n"); return false;
                    }
                    pb.redirectErrorStream(true);
                    Process p=pb.start();
                    BufferedReader br=new BufferedReader(new InputStreamReader(p.getInputStream()));
                    String line; int progress=0;
                    while((line=br.readLine())!=null){
                        log.append(line+"\n");
                        if(line.toLowerCase().contains("download") || line.toLowerCase().contains("writing")){
                            progress+=5; if(progress>95) progress=95; publish(progress);
                        }
                    }
                    int exit=p.waitFor(); publish(100);
                    return exit==0;
                }catch(Exception e){ log.append("Error: "+e.getMessage()+"\n"); return false; }
            }
            protected void process(List<Integer> chunks){ bar.setValue(chunks.get(chunks.size()-1)); }
            protected void done(){
                try{
                    if(get()){ status.setText("FLASH SUCCESS ✔ (Lampu Hijau)"); JOptionPane.showMessageDialog(TSConfigurator.this,"Firmware flashed successfully!"); }
                    else{ status.setText("FLASH FAILED ✖ (Lampu Merah)"); JOptionPane.showMessageDialog(TSConfigurator.this,"Flashing failed!","Error",JOptionPane.ERROR_MESSAGE); }
                }catch(Exception ignored){}
            }
        };
        w.execute();
    }

    /* ================= DOWNLOAD + FLASH ================= */
    private void downloadAndFlash(String urlStr,JTextArea log,JProgressBar bar,JLabel status){
        SwingWorker<Boolean,Integer> worker=new SwingWorker<>() {
            File downloadedFile=null;
            @Override
            protected Boolean doInBackground(){
                try{
                    status.setText("Downloading...");
                    URL url=new URL(urlStr);
                    HttpURLConnection conn=(HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET"); conn.connect();
                    int length=conn.getContentLength();
                    InputStream in=conn.getInputStream();
                    String fileName=urlStr.substring(urlStr.lastIndexOf('/')+1);
                    downloadedFile=new File(System.getProperty("java.io.tmpdir"),fileName);
                    FileOutputStream out=new FileOutputStream(downloadedFile);
                    byte[] buffer=new byte[4096]; int bytesRead,totalRead=0;
                    while((bytesRead=in.read(buffer))!=-1){
                        out.write(buffer,0,bytesRead);
                        totalRead+=bytesRead;
                        if(length>0) publish(totalRead*100/length);
                    }
                    out.close(); in.close();
                    log.append("Downloaded to: "+downloadedFile.getAbsolutePath()+"\n");
                    status.setText("Download complete, flashing...");

                    // Flash
                    ProcessBuilder pb;
                    String path=downloadedFile.getAbsolutePath();
                    if(path.endsWith(".dfu")){
                        pb=new ProcessBuilder(DFU_PATH,"-v","-a","0","-D",path,"-R");
                    } else if(path.endsWith(".bin")){
                        pb=new ProcessBuilder(DFU_PATH,"-v","-a","0","-s","0x08000000:leave","-D",path,"-R");
                    } else { log.append("Unknown file type\n"); return false; }

                    pb.redirectErrorStream(true);
                    Process p=pb.start();
                    BufferedReader br=new BufferedReader(new InputStreamReader(p.getInputStream()));
                    String line; int progress=0;
                    while((line=br.readLine())!=null){
                        log.append(line+"\n");
                        if(line.toLowerCase().contains("download") || line.toLowerCase().contains("writing")){
                            progress+=5; if(progress>95) progress=95; publish(progress);
                        }
                    }
                    int exit=p.waitFor(); publish(100);
                    return exit==0;

                }catch(Exception e){ log.append("Error: "+e.getMessage()+"\n"); return false; }
            }

            @Override
            protected void process(List<Integer> chunks){ bar.setValue(chunks.get(chunks.size()-1)); }

            @Override
            protected void done(){
                try{
                    if(get()){ status.setText("FLASH SUCCESS ✔ (Lampu Hijau)"); JOptionPane.showMessageDialog(TSConfigurator.this,"Firmware flashed successfully!"); }
                    else{ status.setText("FLASH FAILED ✖ (Lampu Merah)"); JOptionPane.showMessageDialog(TSConfigurator.this,"Flashing failed!","Error",JOptionPane.ERROR_MESSAGE); }
                }catch(Exception ignored){}
            }
        };
        worker.execute();
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(()->new TSConfigurator().setVisible(true));
    }
}
